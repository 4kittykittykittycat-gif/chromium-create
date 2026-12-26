"""The places where Forge and we changed the same lines. Everywhere else in a conflict our side is right."""
import re
from pathlib import Path
k=0; used=set()
def rep(t,a,b): assert a in t,(a,t[:300]); return t.replace(a,b,1)
T='eaglercraftonline.ChromiumTag'
R=[
(lambda o,t:'eoUse' in o and 'putBulkData' in t, lambda o,t:rep(t,'float[] v10 =','v1.getSprite().eoUse();\n\t\tfloat[] v10 =')),
(lambda o,t:'keyPlayerList' in o, lambda o,t:'\t\tif (this.minecraft.options.keyPlayerList.isDown()) {\n'),
(lambda o,t:'onClientChat' in t, lambda o,t:rep(t,'addMessage(v4)',f'addMessage({T}.chat(v4, v1.name()))')),
(lambda o,t:'onClientPlayerChat(v0, v2' in t, lambda o,t:rep(t,'addMessage(v10,',f'addMessage({T}.chat(v10, v3),')),
(lambda o,t:'v0.decorate(v11)' in t, lambda o,t:rep(t,'addMessage(v12,',f'addMessage({T}.chat(v12, v3),')),
(lambda o,t:'getFluidSprites' in t, lambda o,t:rep(t,'getFluidSprites(v0, v1, v4);\n','getFluidSprites(v0, v1, v4);\n\t\tfor (TextureAtlasSprite sprite : v6) if (sprite != null) sprite.eoUse();\n')),
(lambda o,t:'RenderNameTagEvent' in t, lambda o,t:rep(t,'v6.getContent()',f'v0 instanceof net.minecraft.world.entity.player.Player p ? {T}.name(p.getGameProfile().getName(), v6.getContent()) : v6.getContent()')),
(lambda o,t:'registerClientLoginChannel' in t, lambda o,t:'\t\tv2.activationHandler = NetworkHooks::registerClientLoginChannel;\n'+o),
(lambda o,t:'eoKeepAll' in o and 'saveAllChunks' in t, lambda o,t:t+'\t\t\tnet.minecraft.world.level.chunk.storage.IOWorker.eoKeepAll();\n'),
(lambda o,t:'instanceof AnvilMenu v2' in t, lambda o,t:o[:o.index('if (this.player.containerMenu')]+t.lstrip()),
(lambda o,t:'instanceof BeaconMenu v2' in t, lambda o,t:o[:o.index('if (this.player.containerMenu')]+t.lstrip()),
]
def fix(m):
    global k; k+=1; o,t=m[1],m[3]
    for i,(c,f) in enumerate(R):
        if c(o,t): used.add(i); return f(o,t)
    return o
for f in sorted(Path('merged').rglob('*.java')):
    s=f.read_text(); n=re.sub(r'<<<<<<<[^\n]*\n(.*?)\|\|\|\|\|\|\|[^\n]*\n(.*?)=======\n(.*?)>>>>>>>[^\n]*\n',fix,s,flags=re.S)
    if n!=s: f.write_text(n)
print(k, "places,", len(used), "of", len(R), "rules used")
# what the decompiler can't know: lost types, and methods it hides
def edit(f, *pairs):
    p = Path('merged') / f; s = p.read_text()
    for a, b in pairs:
        assert a in s, (f, a); s = s.replace(a, b)
    p.write_text(s)
C = 'com.simibubi.create.content.contraptions.'
edit('net/minecraft/world/entity/Entity.java', ('private Stream create$', f'private Stream<{C}AbstractContraptionEntity> create$'), ('private Set create$', f'private Set<{C}AbstractContraptionEntity> create$'),
    ('(Vec3 v0, TriConsumer v1)', f'(Vec3 v0, TriConsumer<{C}Contraption, BlockState, BlockPos> v1)'),
    ('\t\t\tthis.level().findFreePosition(this, v8, v5, v2.width', '\t\t\tfloat eoHeight = v2.height;\n\t\t\tthis.level().findFreePosition(this, v8, v5, v2.width'), ('v1x.add(0.0, -v2.height / 2.0, 0.0)', 'v1x.add(0.0, -eoHeight / 2.0, 0.0)'))
edit('net/minecraft/SystemReport.java', ('\tpublic void setDetail(String v0, String v1) {', '\tpublic Map<String, String> getEntries() {\n\t\treturn this.entries;\n\t}\n\n\tpublic void setDetail(String v0, String v1) {'))
edit('net/minecraft/server/MinecraftServer.java', ('new Thread(SidedThreadGroups.SERVER, ', 'new Thread('), ('import net.minecraftforge.fml.util.thread.SidedThreadGroups;\n', ''))
edit('net/minecraft/server/network/ServerLoginPacketListenerImpl.java', ('State.READY_TO_ACCEPT; // the hub', 'State.NEGOTIATING; // the hub'), ('new Thread(SidedThreadGroups.SERVER, ', 'new Thread('), ('import net.minecraftforge.fml.util.thread.SidedThreadGroups;\n', ''))
edit('net/minecraft/world/level/block/WeatheringCopper.java', ('() -> ImmutableBiMap.<Block, Block>builder()', '() -> chromiummod.Copper.weathering(ImmutableBiMap.<Block, Block>builder()'),
    ('Blocks.OXIDIZED_CUT_COPPER_STAIRS)\n\t\t\t.build()', 'Blocks.OXIDIZED_CUT_COPPER_STAIRS)\n\t\t\t.build())'))
edit('net/minecraft/client/Minecraft.java', ('protected int missTime;', 'public int missTime;'))
edit('net/minecraft/client/gui/Gui.java', ('protected int toolHighlightTimer;', 'public int toolHighlightTimer;'))
edit('net/minecraft/network/Connection.java', ('private Consumer<Connection> activationHandler', 'public Consumer<Connection> activationHandler'))
# Forge looks up who calls this in the stack trace, only to write a warning. A page has no such list.
edit('net/minecraft/network/syncher/SynchedEntityData.java', ('Class.forName(Thread.currentThread().getStackTrace()[2].getClassName())', 'v0'), ('\t\ttry {\n\t\t\tClass<?> v2 = v0;', '\t\t{\n\t\t\tClass<?> v2 = v0;'), ('\t\t} catch (ClassNotFoundException var5) {\n\t\t}\n', '\t\t}\n'))
# next to Forge's "Mods" button
edit('net/minecraft/client/gui/screens/TitleScreen.java', ('.bounds(this.width / 2 - 100, v0 + v1 * 2, 200, 20)', '.bounds(this.width / 2 + 2, v0 + v1 * 2, 98, 20)'))
