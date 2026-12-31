#!/usr/bin/env python3
"""Раскладывает Lexa-src.zip в src/main/{java,resources}. Запускается один раз (workflow prepare)."""
import json, shutil, sys, zipfile, pathlib

root = pathlib.Path('.')
zp = root / 'Lexa-src.zip'
if not zp.exists():
    sys.exit('Lexa-src.zip не найден в корне репозитория')
tmp = root / '_unz'
shutil.rmtree(tmp, ignore_errors=True)
zipfile.ZipFile(zp).extractall(tmp)
kids = list(tmp.iterdir())
src = kids[0] if len(kids) == 1 else tmp

java = root / 'src/main/java'
res = root / 'src/main/resources'
for d in (java, res):
    shutil.rmtree(d, ignore_errors=True)
    d.mkdir(parents=True)

for p in src.rglob('*'):
    if p.is_dir():
        continue
    rel = p.relative_to(src)
    if rel.parts[0] == 'META-INF' or rel.name.endswith('-refmap.json'):
        continue
    dst = (java if p.suffix == '.java' else res) / rel
    dst.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(p, dst)

for f in res.glob('*.mixins.json'):
    j = json.loads(f.read_text(encoding='utf-8'))
    j.pop('refmap', None)
    j['compatibilityLevel'] = 'JAVA_21'
    f.write_text(json.dumps(j, ensure_ascii=False, indent=2), encoding='utf-8')

fm = res / 'fabric.mod.json'
j = json.loads(fm.read_text(encoding='utf-8'))
j.pop('jars', None)
j['version'] = '${version}'
j['depends'] = {'fabricloader': '>=0.18.0', 'minecraft': '~1.21.11', 'java': '>=21', 'fabric-api': '*'}
fm.write_text(json.dumps(j, ensure_ascii=False, indent=2), encoding='utf-8')

shutil.rmtree(tmp)
print('java files:', sum(1 for _ in java.rglob('*.java')))
