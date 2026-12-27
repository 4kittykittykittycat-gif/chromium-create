#!/bin/bash
# The real thing: a Forge server with the Create mod, for the browser to join. forge.sh <folder> [port]
set -euo pipefail
D=$1 P=${2:-25571}; J=${JAVA_HOME_17_X64:?}/bin/java; mkdir -p "$D/mods"
read -r MC F FILE SHA PRJ < <(python3 -c "
import json; c = json.load(open('mod/mod.json')); m = c['mods'][0]; print(c['minecraft'], c['forge'], m['file'], m['sha1'], m['project'])")
if [ ! -f "$D/run.sh" ]; then
	curl -fsSL -o "$D/i.jar" "https://maven.minecraftforge.net/net/minecraftforge/forge/$MC-$F/forge-$MC-$F-installer.jar"
	(cd "$D"; "$J" -jar i.jar --installServer > install.log)
	U=$(curl -fsSL "https://api.modrinth.com/v2/project/$PRJ/version?loaders=%5B%22forge%22%5D&game_versions=%5B%22$MC%22%5D" | python3 -c "
import json, sys; print(next(f['url'] for v in json.load(sys.stdin) for f in v['files'] if f['filename'] == '$FILE'))")
	curl -fsSL -o "$D/mods/$FILE" "$U"; echo "$SHA  $D/mods/$FILE" | sha1sum -c
fi
cd "$D"; echo eula=true > eula.txt
printf 'online-mode=false\nserver-port=%s\nserver-ip=127.0.0.1\nlevel-type=minecraft\\:flat\nspawn-protection=0\nview-distance=5\ngamemode=creative\nlevel-seed=5\nspawn-monsters=false\n' "$P" > server.properties
rm -f in; mkfifo in; sleep 100000 > in &
PATH=$(dirname "$J"):$PATH; tail -f in | "$J" -Xmx2g @libraries/net/minecraftforge/forge/$MC-$F/unix_args.txt nogui
