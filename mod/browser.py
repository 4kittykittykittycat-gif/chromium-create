#!/usr/bin/env python3
"""browser.py <folder with our own files>: what our own files do differently with mods. mod/check.sh and scripts/apply_patches.py run it."""
import sys
from pathlib import Path
D = Path(sys.argv[1])


def edit(f, *pairs):
    p = D / f
    s = p.read_text()
    for a, b in pairs:
        if a not in s:
            sys.exit(f"browser.py: {f} has no {a!r}")
        s = s.replace(a, b, 1)
    p.write_text(s)


M = "net/lax1dude/eaglercraft/v1_8/minecraft/"
# the numbers of blocks and items that the world was saved with
edit(M + "WorldHost.java", ("source.createAccess(level);\n", "source.createAccess(level);\n\t\taccess.readAdditionalLevelSaveData();\n"))
# Forge's handshake: page and worker are two programs, so the page gets the world's numbers and settings like from a server
edit(M + "WorldClient.java", ("new Connection(PacketFlow.CLIENTBOUND);\n", "new Connection(PacketFlow.CLIENTBOUND);\n\t\tc.activationHandler = net.minecraftforge.network.NetworkHooks::registerClientLoginChannel;\n"))
# realms say in every list, also in our other versions, that they need the mod
edit("eaglercraftonline/RealmHost.java", ("SharedConstants.getCurrentVersion().getName()", 'SharedConstants.getCurrentVersion().getName() + "-Create"'))
edit("eaglercraftonline/EaglercraftOnlineBuild.java", ('" by maz_35"', '" by maz_35, Create 6.0.8 by simibubi"'))
# the chunk thread: Forge's models say themselves which layers they are drawn in. In more than one, or with models of their own, the game builds that piece of land
edit("eaglercraftonline/TerrainTables.java", ("				if (model == 0) flags |= FOREIGN;\n", """				var layers = Minecraft.getInstance().getBlockRenderer().getBlockModel(s).getRenderTypes(s, RandomSource.create(42L), net.minecraftforge.client.model.data.ModelData.EMPTY).asList();
				if (layers.size() == 1) layer = Terrain.layer(layers.get(0));
				if (model == 0 || layers.size() != 1) flags |= FOREIGN;
"""))
