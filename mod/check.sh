#!/bin/bash
# check.sh: type check of our changed files against Forge's version of the game, in seconds. PORT_DIR has the unlocked dump.
cd "$(dirname "$0")/.."; W=${PORT_DIR:-/home/claude/port}; K=$W/check; rm -rf "$K"; mkdir -p "$K"/{out,shared,ours}
python3 -I scripts/layers.py files 1.20.1 "$K/ours" || exit 1
python3 -I mod/browser.py "$K/ours" || exit 1
[ -d mod/src ] && cp -r mod/src/. "$K/ours"
cp -r shared/platform/src/main/java/. "$K/shared"; rm -rf "$K/shared/org/lwjgl"
CP=$W/modded.jar:$(ls "$W"/pack/libs/*.jar "$W"/pack/dl/libs/*.jar | grep -vE "/(fmlcore|javafmllanguage|eventbus|forgespi|fmlloader|mixin|mergetool|fmlearlydisplay|modlauncher|coremods|accesstransformers|lowcodelanguage|mclanguage)-" | paste -sd:)
javac -proc:none -nowarn -Xmaxerrs 900 -d "$K/out" -cp "$CP" -sourcepath "$K/shared" $(find "$K/ours" "$W/merged" -name '*.java') 2>&1 | grep -v '^Picked\|^Note' | sed "s|^$K/||;s|^$W/||" > "$K/log"
grep 'error:' "$K/log" | grep -v '^shared' > "$K/err"; wc -l < "$K/err"
