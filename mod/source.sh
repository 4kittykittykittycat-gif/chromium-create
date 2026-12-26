#!/bin/bash
# source.sh <work dir with pack/>: Forge's classes with Mojang's names (modded.jar) and the source of the ones we change (forge/)
set -e; R=$(cd "$(dirname "$0")/.." && pwd); cd "$1"
unzip -qo pack/in/mcp_config*.zip config/joined.tsrg; python3 -I $R/mod/names.py config/joined.tsrg pack/dl/client.txt pack/classes modded.jar
ASM=$(ls pack/libs/asm-9*.jar pack/libs/asm-tree*.jar | paste -sd:); mkdir -p tc; javac -cp $ASM -d tc $R/mod/Locals.java; mv modded.jar m0.jar; java -cp tc:$ASM Locals m0.jar modded.jar flags; rm m0.jar
python3 -I - "$R" <<'P'
import sys, zipfile
from pathlib import Path
R = Path(sys.argv[1]); names = set()
for d in ("versions/1.20.1/patches", "mod/patches"):
    for p in (R / d).rglob("*.patch"): names.add(p.relative_to(R / d).as_posix()[:-11])
z = zipfile.ZipFile("modded.jar")
with zipfile.ZipFile("ours-forge.jar", "w") as o:
    for i in z.namelist():
        if i[:-6].split("$")[0] in names: o.writestr(i, z.read(i))
P
java -cp tc:$ASM Locals ours-forge.jar ours-n.jar
rm -rf forge; java -Xmx5g -jar pack/dl/vineflower.jar --include-runtime=current "--indent-string=	" --log-level=error $(printf -- '-e=%s ' pack/dl/libs/*.jar) -e=modded.jar ours-n.jar --folder forge
