#!/data/data/com.termux/files/usr/bin/bash
# Termux: bash push_to_github.sh
# Нужно: pkg install git ; termux-setup-storage ; токен GitHub (Settings → Developer settings → PAT, право repo)
set -e
BASE="/storage/emulated/0/рп/лаунчер"
REPO="lavery10/space-rp"   # <-- поменяй на свой репозиторий (создай пустой на github.com)

# ищем папку с gradlew
ROOT=$(dirname "$(find "$BASE" -maxdepth 3 -name gradlew | head -1)")
[ -f "$ROOT/gradlew" ] || { echo "gradlew не найден в $BASE"; exit 1; }
cd "$ROOT"

git config --global --add safe.directory "$ROOT"
git config --global user.name  "lavery10"
git config --global user.email "poolloniano@gmail.com"

mkdir -p .github/workflows
cp "$(dirname "$0")/build.yml" .github/workflows/build.yml 2>/dev/null || true
[ -f .github/workflows/build.yml ] || { echo "Положи build.yml рядом со скриптом"; exit 1; }

printf '/build\n/app/build\n.gradle\nlocal.properties\n.idea\n*.iml\n' > .gitignore

[ -d .git ] || git init -b main
git add -A
git commit -m "CrossRP launcher" || true

read -s -p "GitHub токен: " TOKEN; echo
git remote remove origin 2>/dev/null || true
git remote add origin "https://$TOKEN@github.com/$REPO.git"
git push -u origin main --force
git remote set-url origin "https://github.com/$REPO.git"
echo "Готово. Открой https://github.com/$REPO/actions"
