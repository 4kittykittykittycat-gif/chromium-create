#!/bin/bash
# build.sh <cache> <work>: everything between "the game is downloaded" and "gradle can compile it with Forge and the mod"
set -euo pipefail; cd "$(dirname "$0")/.."; R=$PWD; cache=$(realpath "$1"); mkdir -p "$2"; W=$(realpath "$2"); mkdir -p "$W/pack"
if [ ! -f "$W/pack/done" ]; then # GitHub keeps it for the next build
sudo apt-get update -q > /dev/null; sudo apt-get install -yq xvfb libgl1-mesa-dri libglx-mesa0 > /dev/null
JAVA_HOME=$JAVA_HOME_17_X64 PATH=$JAVA_HOME_17_X64/bin:$PATH python3 -I mod/dump/dump.py "$cache/forge" "$W/pack" > "$W/dump.log" 2>&1 || { tail -30 "$W/dump.log"; exit 1; }
touch "$W/pack/done"; fi
ln -sfn "$cache/dl" "$W/pack/dl"
mod/source.sh "$W"
python3 -I mod/merge.py 1.20.1 "$cache/game/java" "$W/forge" "$W/merged" | head -c 300 || true
(cd "$W"; python3 -I "$R/mod/resolve.py")
