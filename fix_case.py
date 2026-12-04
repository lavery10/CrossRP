# Чинит регистр в #include (автор собирал на Windows, Linux регистр различает)
import os, re
ROOT = 'app/src/main/cpp'
allf = []
for r, d, f in os.walk(ROOT):
    for x in f:
        allf.append(os.path.relpath(os.path.join(r, x), ROOT).replace(os.sep, '/'))
suffix = set()
for p in allf:
    parts = p.split('/')
    for i in range(len(parts)):
        suffix.add('/'.join(parts[i:]))
lowsuf = {}
for s in suffix:
    lowsuf.setdefault(s.lower(), []).append(s)
rx = re.compile(r'(#\s*include\s*")([^"]+)(")')
fixed = 0
for p in allf:
    if not p.endswith(('.h', '.hpp', '.cpp', '.c', '.inc', '.cc')):
        continue
    fp = os.path.join(ROOT, p)
    t = open(fp, encoding='utf-8', errors='surrogateescape', newline='').read()
    def sub(m):
        global fixed
        raw = m.group(2)
        inc = raw.replace('\\', '/')
        pre = ''
        while inc.startswith('../') or inc.startswith('./'):
            k = 3 if inc.startswith('../') else 2
            pre += inc[:k]; inc = inc[k:]
        if inc in suffix:
            return m.group(0)
        c = lowsuf.get(inc.lower())
        if not c:
            return m.group(0)
        fixed += 1
        return m.group(1) + pre + sorted(c)[0] + m.group(3)
    n = rx.sub(sub, t)
    if n != t:
        open(fp, 'w', encoding='utf-8', errors='surrogateescape', newline='').write(n)
print('fixed includes:', fixed)
