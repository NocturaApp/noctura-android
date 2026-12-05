#!/bin/sh
# Pune APK-ul într-un release GitHub, din release.yml. Un tag face o versiune
# stabilă; un push pe main face un pre-release de test, v$NOCTURA_VERSION, legat
# de commit-ul lui. Din cele de test păstrăm doar ultimele KEEP, cu tot cu tag.
# Folosire: scripts/publish-release.sh app-release.apk
# (cu GH_TOKEN, GITHUB_REF_TYPE, GITHUB_SHA și NOCTURA_VERSION)
set -eu

KEEP=5
tag="v$NOCTURA_VERSION"
# Același nume în fiecare release: UpdateCheck.kt și site-ul îl caută după el.
cp "$1" noctura-android.apk

if [ "$GITHUB_REF_TYPE" = tag ]; then
    gh release create "$tag" noctura-android.apk --generate-notes
    exit 0
fi

gh release create "$tag" noctura-android.apk --prerelease --target "$GITHUB_SHA" \
    --title "$tag" --generate-notes

# Lista vine de la cel mai nou; ce trece de primele KEEP pleacă.
gh release list --limit 100 --json tagName,isPrerelease \
    --jq '.[] | select(.isPrerelease) | .tagName' |
    tail -n +$((KEEP + 1)) |
    while read -r old; do
        gh release delete "$old" --yes --cleanup-tag
    done
