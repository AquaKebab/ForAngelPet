#!/usr/bin/env python3
"""intermediary -> Mojang names в src/main (java). Приоритет: 1.21.11, запасной: 1.21.1.
Меняет class_N / method_N / field_N, а также строки миксинов (Lnet/minecraft/class_N;, "method = ...")."""
import json, re, sys, urllib.request, pathlib, collections

ROOT = pathlib.Path('src/main')
VERSIONS = ['1.21.11', '1.21.1']

def get(url):
    with urllib.request.urlopen(url, timeout=120) as r:
        return r.read().decode('utf-8')

def moj_url(ver):
    man = json.loads(get('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json'))
    vurl = next(v['url'] for v in man['versions'] if v['id'] == ver)
    return json.loads(get(vurl))['downloads']['client_mappings']['url']

PRIM = {'int': 'I', 'long': 'J', 'boolean': 'Z', 'byte': 'B', 'short': 'S',
        'char': 'C', 'float': 'F', 'double': 'D', 'void': 'V'}

def load(ver):
    # intermediary v1: CLASS obf inter | FIELD owner desc obf inter | METHOD owner desc obf inter
    cls_o2i, meth_i, fld_i = {}, {}, {}
    for line in get(f'https://raw.githubusercontent.com/FabricMC/intermediary/master/mappings/{ver}.tiny').splitlines():
        p = line.split('\t')
        if p[0] == 'CLASS':
            cls_o2i[p[1]] = p[2]
        elif p[0] == 'METHOD':
            meth_i[(p[1], p[3], p[2])] = p[4]
        elif p[0] == 'FIELD':
            fld_i[(p[1], p[3])] = p[4]
    txt = get(moj_url(ver))
    moj2obf, obf2moj = {}, {}
    cur = None
    members = []
    for line in txt.splitlines():
        if not line or line.startswith('#'):
            continue
        if not line.startswith(' '):
            a, b = line.rstrip(':').split(' -> ')
            b = b.replace('.', '/')   # unobfuscated classes: dots -> slashes (как в tiny)
            moj2obf[a] = b; obf2moj[b] = a
            cur = b
        else:
            members.append((cur, line.strip()))
    def d(t):
        dims = 0
        while t.endswith('[]'):
            t = t[:-2]; dims += 1
        if t in PRIM: s = PRIM[t]
        else: s = 'L' + moj2obf.get(t, t).replace('.', '/') + ';'
        return '[' * dims + s
    cls_map, meth_map, fld_map = {}, {}, {}
    for o, i in cls_o2i.items():
        if o in obf2moj:
            cls_map[i] = obf2moj[o]
    for owner, m in members:
        left, obf = m.split(' -> ')
        left = re.sub(r'^\d+:\d+:', '', left)
        if '(' in left:
            ret, rest = left.split(' ', 1)
            name, args = rest.split('(', 1)
            args = args.rstrip(')')
            desc = '(' + ''.join(d(a) for a in args.split(',') if a) + ')' + d(ret)
            inter = meth_i.get((owner, obf, desc))
            if inter: meth_map[inter] = name
        else:
            _, name = left.split(' ', 1)
            inter = fld_i.get((owner, obf))
            if inter: fld_map[inter] = name
    cls_map = {k.replace('net/minecraft/', ''): v for k, v in cls_map.items()}
    return cls_map, meth_map, fld_map

CLS, METH, FLD, BARE = {}, {}, {}, {}
for v in reversed(VERSIONS):          # старая версия первой, новая перекрывает
    c, m, f = load(v)
    CLS.update(c); METH.update(m); FLD.update(f)
    for k, val in c.items():
        if '$' in k:
            BARE[k.split('$')[-1]] = val
    print(v, 'classes', len(c), 'methods', len(m), 'fields', len(f))

miss = collections.Counter()

def full(num, inner):
    chain = ['class_' + num] + re.findall(r'class_\d+', inner)
    out = CLS.get('$'.join(chain))
    if out is None:
        miss['$'.join(chain)] += 1
        return None, None
    dotted = out.replace('$', '.')
    return dotted, dotted.split('.')[-1]

def slash_sub(m):
    chain = ['class_' + m.group(1)] + re.findall(r'class_\d+', m.group(2) or '')
    r = CLS.get('$'.join(chain))
    if r is None:
        miss['$'.join(chain)] += 1
        return m.group(0)
    return r.replace('.', '/')

def dot_sub(m):
    d, _ = full(m.group(1), m.group(2) or '')
    return d if d else m.group(0)

def bare_sub(m):
    k = 'class_' + m.group(1)
    c = CLS.get(k) or BARE.get(k)
    if c is None:
        miss[k] += 1
        return m.group(0)
    return c.replace('$', '.').split('.')[-1]

def meth_sub(m):
    r = METH.get('method_' + m.group(1))
    if r is None:
        miss['method_' + m.group(1)] += 1
        return m.group(0)
    return r

def fld_sub(m):
    r = FLD.get('field_' + m.group(1))
    if r is None:
        miss['field_' + m.group(1)] += 1
        return m.group(0)
    return r

RX_SLASH = re.compile(r'net/minecraft/class_(\d+)((?:\$class_\d+)*)')
RX_DOT = re.compile(r'net\.minecraft\.class_(\d+)((?:[.$]class_\d+)*)')
RX_BARE = re.compile(r'\bclass_(\d+)\b')
RX_M = re.compile(r'\bmethod_(\d+)\b')
RX_F = re.compile(r'\bfield_(\d+)\b')

files = list(ROOT.rglob('*.java'))
for f in files:
    s = f.read_text(encoding='utf-8')
    o = s
    s = RX_SLASH.sub(slash_sub, s)
    s = RX_DOT.sub(dot_sub, s)
    s = RX_BARE.sub(bare_sub, s)
    s = RX_M.sub(meth_sub, s)
    s = RX_F.sub(fld_sub, s)
    if s != o:
        f.write_text(s, encoding='utf-8')

rep = ['files: %d' % len(files), 'unmapped tokens: %d unique, %d uses' % (len(miss), sum(miss.values()))]
rep += ['%6d %s' % (n, k) for k, n in miss.most_common(300)]
pathlib.Path('scripts/remap-report.txt').write_text('\n'.join(rep), encoding='utf-8')
print('\n'.join(rep[:30]))
