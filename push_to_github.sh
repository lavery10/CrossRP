#!/data/data/com.termux/files/usr/bin/bash
# Termux: bash push_to_github.sh
# Заранее: pkg install git ; termux-setup-storage ; токен GitHub (PAT, право repo)
set -e
BASE="/storage/emulated/0/рп/лаунчер"
USER_GH="lavery10"
REPO="$USER_GH/CrossRP"
EMAIL="poolloniano@gmail.com"

GW=$(find "$BASE" -maxdepth 3 -name gradlew | head -1)
[ -n "$GW" ] || { echo "gradlew не найден в $BASE"; exit 1; }
ROOT=$(dirname "$GW")
cd "$ROOT"
echo "Проект: $ROOT"

git config --global --add safe.directory "$ROOT"
git config --global user.name  "$USER_GH"
git config --global user.email "$EMAIL"

cat > fix_case.py <<'PYEOF'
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
PYEOF
mkdir -p .github/workflows
cat > .github/workflows/build.yml <<'YML'
name: Build APK

on:
  push:
    branches: [main, master]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    timeout-minutes: 60
    steps:
      - uses: actions/checkout@v4

      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 17


      - name: Install NDK + CMake
        run: |
          SM=$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager
          yes | $SM --licenses >/dev/null || true
          $SM "platforms;android-34" "build-tools;34.0.0" "ndk;26.2.11394342" "cmake;3.22.1"

      # AGP 8.2.1 не работает с gradle-9.0-milestone из wrapper, берём Gradle 8.4
      - uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: 8.4

      - name: Fix build files for CI
        run: |
          rm -f local.properties
          python3 fix_case.py
          # мёртвые/лишние репозитории
          sed -i "/artifacts.applovin.com/d; /mint.splunk.com/d" build.gradle
          echo "sdk.dir=$ANDROID_HOME" > local.properties

      - name: Keystore
        env:
          KS_B64: ${{ secrets.KEYSTORE_B64 }}
        run: |
          if [ -n "$KS_B64" ]; then
            echo "$KS_B64" | base64 -d > app/bkuzn.jks
          else
            rm -f app/bkuzn.jks
            keytool -genkeypair -v -keystore app/bkuzn.jks -alias bkuzn0 \
              -keyalg RSA -keysize 2048 -validity 10000 \
              -storepass bkuzn228 -keypass bkuzn228 \
              -dname "CN=CrossRP, O=CrossRP, C=RU"
            cp app/bkuzn.jks "$RUNNER_TEMP/new-keystore.jks"
          fi

      - name: Build release APK
        run: gradle :app:assembleVer_release --no-daemon --stacktrace

      - uses: actions/upload-artifact@v4
        with:
          name: CrossRP-apk
          path: app/build/outputs/apk/**/*.apk

      - name: Save generated keystore (первый запуск)
        run: test -f "$RUNNER_TEMP/new-keystore.jks" && cp "$RUNNER_TEMP/new-keystore.jks" ./new-keystore.jks || true

      - uses: actions/upload-artifact@v4
        with:
          name: keystore-СОХРАНИ
          path: new-keystore.jks
          if-no-files-found: ignore
YML

printf '/build\n/app/build\n.gradle\nlocal.properties\n.idea\n*.iml\n' > .gitignore

[ -d .git ] || git init -b main
git add -A
git commit -m "CrossRP launcher" || true
git branch -M main

read -s -p "GitHub токен: " TOKEN; echo
git remote remove origin 2>/dev/null || true
git remote add origin "https://$USER_GH:$TOKEN@github.com/$REPO.git"
git push -u origin main --force
git remote set-url origin "https://github.com/$REPO.git"
echo "Готово: https://github.com/$REPO/actions"
