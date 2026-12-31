#!/usr/bin/env python3
"""Кодмод #1: механические правки под API 1.21.11, ведомые логом сборки (ветка build-log).
Запуск: python3 scripts/port1.py _log/logs/build.log
Правит только строки, на которых javac сообщил ошибку."""
import re, sys, collections, pathlib

LOG = pathlib.Path(sys.argv[1])
SRC = pathlib.Path('src/main/java')

errs = collections.defaultdict(lambda: collections.defaultdict(set))   # file -> line -> {msgs}
L = LOG.read_text(encoding='utf-8', errors='ignore').splitlines()
for i, l in enumerate(L):
    m = re.match(r'.*/src/main/java/(.*?\.java):(\d+): error: (.*)', l)
    if not m:
        continue
    msg = m.group(3)
    if msg == 'cannot find symbol':
        for j in range(i + 1, min(i + 6, len(L))):
            if 'symbol:' in L[j]:
                msg = 'SYM ' + L[j].split('symbol:')[1].strip()
    errs[m.group(1)][int(m.group(2))].add(msg)

def calls(line, name):
    """[(start_of_dot, open_paren, close_paren, [args])] для '.name(' на одной строке (с балансом скобок)."""
    out = []
    for m in re.finditer(r'\.' + name + r'\(', line):
        o = m.end() - 1
        d, k, args, cur, instr, esc = 0, o, [], o + 1, False, False
        while k < len(line):
            c = line[k]
            if instr:
                if esc: esc = False
                elif c == '\\': esc = True
                elif c == '"': instr = False
            elif c == '"': instr = True
            elif c in '([{': d += 1
            elif c in ')]}':
                d -= 1
                if d == 0:
                    args.append(line[cur:k].strip()); break
            elif c == ',' and d == 1:
                args.append(line[cur:k].strip()); cur = k + 1
            k += 1
        else:
            continue
        out.append((m.start(), o, k, args))
    return out

def rewrite(line, name, fn):
    for st, o, c, args in sorted(calls(line, name), reverse=True):
        new = fn(args)
        if new is not None:
            line = line[:st] + new + line[c + 1:]
    return line

OR = {'getInt': ('getIntOr', '0'), 'getLong': ('getLongOr', '0L'), 'getBoolean': ('getBooleanOr', 'false'),
      'getString': ('getStringOr', '""'), 'getDouble': ('getDoubleOr', '0.0'), 'getFloat': ('getFloatOr', '0.0F'),
      'getShort': ('getShortOr', '(short) 0'), 'getByte': ('getByteOr', '(byte) 0')}
ARR = {'getIntArray': 'new int[0]', 'getLongArray': 'new long[0]', 'getByteArray': 'new byte[0]'}

stats = collections.Counter()
UUIDC = 'net.minecraft.core.UUIDUtil.CODEC'

def fix_line(line, msgs, file):
    o = line
    text = ' | '.join(msgs)
    opt = any(x for x in msgs if 'Optional<' in x or 'bad type in conditional' in x or 'bad operand' in x
              or 'for-each not applicable' in x or re.search(r'no suitable method found for (min|max|valueOf)', x)
              or 'lossy' in x)
    if opt:
        for n, (nn, d) in OR.items():
            line = rewrite(line, n, lambda a, nn=nn, d=d: f'.{nn}({a[0]}, {d})' if len(a) == 1 else None)
        for n, d in ARR.items():
            line = rewrite(line, n, lambda a, n=n, d=d: f'.{n}({a[0]}).orElse({d})' if len(a) == 1 else None)
        line = rewrite(line, 'getCompound', lambda a: f'.getCompoundOrEmpty({a[0]})' if len(a) == 1 else None)
        if line != o: stats['nbt-optional'] += 1
    if any('getList in class CompoundTag' in x for x in msgs):
        line = rewrite(line, 'getList', lambda a: f'.getListOrEmpty({a[0]})' if len(a) == 2 else None)
        stats['getList'] += 1
    if any('contains in class CompoundTag' in x for x in msgs):
        line = rewrite(line, 'contains', lambda a: f'.contains({a[0]})' if len(a) == 2 else None)
        stats['contains'] += 1
    if any('SYM method putUUID' in x for x in msgs):
        line = rewrite(line, 'putUUID', lambda a: f'.store({a[0]}, {UUIDC}, {a[1]})' if len(a) == 2 else None)
        stats['putUUID'] += 1
    if any('SYM method getUUID' in x for x in msgs):
        line = rewrite(line, 'getUUID', lambda a: f'.read({a[0]}, {UUIDC}).orElse(null)' if len(a) == 1 else None)
        stats['getUUID'] += 1
    if any('SYM method hasUUID' in x for x in msgs):
        line = rewrite(line, 'hasUUID', lambda a: f'.contains({a[0]})' if len(a) == 1 else None)
        stats['hasUUID'] += 1
    if any('isClientSide has private access' in x for x in msgs):
        line = re.sub(r'(?<=\.)isClientSide\b(?!\s*\()', 'isClientSide()', line)
        stats['isClientSide'] += 1
    if any('selected has private access' in x for x in msgs):
        line = re.sub(r'(\S+)\.selected\s*=\s*([^;]+);', r'\1.setSelectedSlot(\2);', line)
        line = re.sub(r'\.selected\b(?!\s*\()', '.getSelectedSlot()', line)
        stats['selected'] += 1
    if any('no suitable method found for create(ServerLevel)' in x for x in msgs):
        line = rewrite(line, 'create', lambda a: f'.create({a[0]}, net.minecraft.world.entity.EntitySpawnReason.COMMAND)' if len(a) == 1 else None)
        stats['create'] += 1
    if any('no suitable method found for spawnAtLocation(ItemStack)' in x for x in msgs):
        line = re.sub(r'(?<![\w.])(this\.)?spawnAtLocation\(([^;]*)\)',
                      lambda m: f'{m.group(1) or ""}spawnAtLocation((net.minecraft.server.level.ServerLevel) this.level(), {m.group(2)})', line, count=1)
        stats['spawnAtLocation'] += 1
    return line

changed = 0
for rel, lines in errs.items():
    f = SRC / rel
    if not f.exists():
        continue
    src = f.read_text(encoding='utf-8').split('\n')
    mod = False
    for ln, msgs in lines.items():
        if ln - 1 < len(src):
            n = fix_line(src[ln - 1], msgs, rel)
            if n != src[ln - 1]:
                src[ln - 1] = n; mod = True
    if mod:
        f.write_text('\n'.join(src), encoding='utf-8'); changed += 1
print('files changed:', changed, dict(stats))
