#!/data/data/com.termux/files/usr/bin/bash
# Использование: cd GRx64 && bash patch_crossrp.sh
# Меняет ссылки, название, сервер, кэш. Пакет com.bkuzn.* НЕ переименовывается.
set -e
M=app/src/main
[ -d "$M" ] || { echo "Запусти из папки GRx64"; exit 1; }

# 1. Соцсети
F=$M/java/com/bkuzn/launcher/api/API.java
sed -i 's#https://t.me/bkuzn#https://t.me/CrossRP#g; s#"https://vk.com/bkuzn"#""#' $F

# 2. Кэш
sed -i 's#CACHE_URL = ".*";#CACHE_URL = "https://github.com/lavery10/Cross-RP-tex/releases/download/cache/cache.zip";#' \
  $M/java/com/bkuzn/launcher/activities/LoadGameActivity.java

# 3. Сетевая конфигурация (без user-сертификатов и без cleartext)
cat > $M/res/xml/network_security_config.xml <<'X'
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
</network-security-config>
X
# Если игровой сервер/queries идут по HTTP, верни cleartextTrafficPermitted="true".
# Игра на сервер подключается по UDP (RakNet), на это конфиг не влияет.

# 4. Сервер в нативке
sed -i 's#"84.54.82.234"#"5.182.4.101"#; s#iPort = 7777#iPort = 6345#' $M/cpp/multiplayer/bkuzn.h

# 5. Название
sed -i 's#GOLD PARAHA#Cross RP#g' $M/res/values/strings.xml $M/res/layout/*.xml
sed -i 's#Пиздец By t.me/bkuzn#Cross RP#' $M/res/layout/dialog.xml

echo "Готово. Проверь: git diff"
echo "Дальше вручную: keystore в build.gradle, SignatureChecker, google-services.json, иконки."
