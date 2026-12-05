#!/bin/sh
# Face o singură dată cheia cu care se semnează APK-urile din release-uri și o
# pune în secretele repo-ului de pe GitHub. Parola e aleatoare și nu apare pe
# ecran; cheia și parola rămân în ~/Documents/noctura-signing, în afara repo-ului.
# Păstrează folderul acela (de exemplu și într-un manager de parole): fără el,
# o versiune nouă nu se mai poate instala peste cea veche.
set -eu

# Pe Mac, `keytool` din PATH e doar un înlocuitor care cere Java; cel adevărat
# vine cu Java 17 din Homebrew, același cu care se construiește aplicația.
for java in "${JAVA_HOME:-}" /opt/homebrew/opt/openjdk@17 /usr/local/opt/openjdk@17; do
    if [ -n "$java" ] && [ -x "$java/bin/keytool" ]; then
        PATH="$java/bin:$PATH"
        break
    fi
done

repo=NocturaApp/noctura-android
dir="$HOME/Documents/noctura-signing"
key="$dir/noctura.jks"

if [ -e "$key" ]; then
    echo "Cheia există deja: $key. Nu o suprascriu."
    exit 1
fi
mkdir -p "$dir"
chmod 700 "$dir"

# Un keystore PKCS12 are aceeași parolă pentru fișier și pentru cheie.
password=$(openssl rand -base64 24)
printf '%s\n' "$password" > "$dir/password.txt"
chmod 600 "$dir/password.txt"

keytool -genkeypair -keystore "$key" -alias noctura \
    -keyalg RSA -keysize 4096 -validity 36500 \
    -dname "CN=Noctura" -storepass "$password" -keypass "$password"

base64 -i "$key" | gh secret set NOCTURA_KEYSTORE_BASE64 -R "$repo"
printf '%s' "$password" | gh secret set NOCTURA_KEYSTORE_PASSWORD -R "$repo"
printf '%s' "$password" | gh secret set NOCTURA_KEY_PASSWORD -R "$repo"
gh secret set NOCTURA_KEY_ALIAS -R "$repo" --body noctura

echo "Gata. Cheia și parola sunt în $dir; păstrează-le bine."
