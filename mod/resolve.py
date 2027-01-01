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
# client mods, emotes, chunks in Rust: Forge's line stays, ours goes into it
M='eaglercraftonline.mods.Mods.'
def arm(o,t):
    t=rep(t,'if (v0.isUsingItem() && v0.getUseItemRemainingTicks() > 0',f"""if (v10 && {M}OLD.blocks(v0)) {{
						this.applyItemArmTransform(v7, v11, v6);
						if (v4 > 0.0F) {{
							this.applyItemArmAttackTransform(v7, v11, v4);
						}}

						eaglercraftonline.mods.game.OldAnimations.pose(v7, v11);
					}} else if (v0.isUsingItem() && v0.getUseItemRemainingTicks() > 0""")
    swing=f"""\n\t\t\t\t\t\t\t\tif (v4 > 0.0F && {M}OLD.isOn()) {{\n\t\t\t\t\t\t\t\t\tthis.applyItemArmAttackTransform(v7, v11, v4);\n\t\t\t\t\t\t\t\t}}\n"""
    for start in ('this.applyEatTransform(v7, v1, v11, v5);','case BOW:'):
        i=t.index(start); j=t.index('this.applyItemArmTransform(v7, v11, v6);',i)+len('this.applyItemArmTransform(v7, v11, v6);'); t=t[:j]+swing+t[j:]
    return t
def cross(o,t):
    blit='v0.blit(GUI_ICONS_LOCATION, (this.screenWidth - 15) / 2, (this.screenHeight - 15) / 2, 0, 0, 15, 15);'; i=o.index('v0.pose().pushPose();'); end='v0.pose().popPose();'; j=o.index(end,i)+len(end)
    return rep(t,blit,o[i:j])
R+=[
(lambda o,t:'EmoteWheel.scroll' in o, lambda o,t:o[:o.index('\t\t\tdouble v3')]+t),
(lambda o,t:'keyMappings = ArrayUtils' in o, lambda o,t:rep(o,'public final KeyMapping[]','public KeyMapping[]')),
(lambda o,t:'Mods.CROSSHAIR' in o, cross),
(lambda o,t:'Mods.EFFECTS' in o, lambda o,t:rep(t,'if (!v1.isEmpty())',f'if (!{M}EFFECTS.isOn() && !v1.isEmpty())')),
(lambda o,t:'ModListScreen' in t and 'ModsScreen' in o, lambda o,t:o+t),
(lambda o,t:'Map<String, ModelPart> children' in o, lambda o,t:t),
(lambda o,t:'AbstractClientPlayerAccessor' in t, lambda o,t:t+o[o.index('\n')+1:]),
(lambda o,t:'Mods.SPRINT' in o, lambda o,t:rep(t,'this.minecraft.options.keySprint.isDown()',f'(this.minecraft.options.keySprint.isDown() || {M}SPRINT.isOn())')),
(lambda o,t:'Mods.ZOOM.factor' in o, lambda o,t:rep(t,'(this, v0, v1, v3, v2);',f'(this, v0, v1, v3, v2) * {M}ZOOM.factor();')),
(lambda o,t:'OldAnimations.pose' in o, arm),
(lambda o,t:'Mods.OLD.still' in o, lambda o,t:rep(t,'float v3 = v0',f'float v3 = {M}OLD.still() ? 1.0F : v0')),
(lambda o,t:'Mods.OUTLINE' in o, lambda o,t:rep(t,'RenderType.lines()',f'{M}OUTLINE.line()')),
(lambda o,t:'class RenderChunkInfo' in o, lambda o,t:rep(rep(t,'static class RenderChunkInfo','public static class RenderChunkInfo'),'\t\tfinal ChunkRenderDispatcher.RenderChunk chunk','\t\tpublic final ChunkRenderDispatcher.RenderChunk chunk')),
(lambda o,t:'Mods.FULLBRIGHT' in o, lambda o,t:rep(t,'float v28 = this',f'float v28 = {M}FULLBRIGHT.isOn() ? 15.0F : this')),
(lambda o,t:'GLINT' in o and 'getRenderPasses' in t, lambda o,t:rep(t,'if (hasAnimatedTexture(v0) && v0.hasFoil())',f'if (hasAnimatedTexture(v0) && v0.hasFoil() && !{M}GLINT.none(false))')),
(lambda o,t:'GLINT.none(true)' in o, lambda o,t:rep(t,'v7.hasFoil()',f'v7.hasFoil() && !{M}GLINT.none(true)')),
(lambda o,t:'GLINT' in o and 'if (!v3)' in t, lambda o,t:rep(t,'if (!v3)',f'if (!v3 || {M}GLINT.none(false))')),
(lambda o,t:'eoDance' in o and 'new Pre(v0, this' in t, lambda o,t:rep(o,'\t\tsuper.render(v0, v1, v2, v3, v4, v5);\n',t)),
(lambda o,t:'Mods.OLD.blocks' in o and 'onGetArmPose' in t, lambda o,t:o[:o.index('\t\tItemStack v2')]+t),
]
def fix(m):
    global k; k+=1; o,t=m[1],m[3]
    for i,(c,f) in enumerate(R):
        if c(o,t): used.add(i); return f(o,t)
    return o
for f in sorted(Path('merged').rglob('*.java')):
    s=f.read_text(); n=re.sub(r'<<<<<<<[^\n]*\n(.*?)\|\|\|\|\|\|\|[^\n]*\n(.*?)=======\n(.*?)>>>>>>>[^\n]*\n',fix,s,flags=re.S)
    # JetBrains' notes for an editor aren't there when we compile, Java's own are
    n=n.replace('import org.jetbrains.annotations.NotNull;','import javax.annotation.Nonnull;').replace('@NotNull','@Nonnull').replace('import org.jetbrains.annotations.Nullable;','import javax.annotation.Nullable;')
    n=re.sub(r'(import javax\.annotation\.(\w+);\n)(.*?)\1',r'\1\3',n,flags=re.S).replace('import org.spongepowered.asm.mixin.injection.Coerce;\n','').replace('@Coerce ','')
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
# Forge finds every key of a place by itself, Zoom next to the saved hotbars too
edit('net/minecraft/client/KeyMapping.java', ('\n\t\tif (v2 != ZOOM && ZOOM != null && ZOOM.key.equals(v0)) {\n\t\t\tZOOM.setDown(v1);\n\t\t}\n', ''))
# mods could invent ways to hold a thing while the game runs. Nobody here does, and source code can't say how
p = Path('merged/net/minecraft/client/model/HumanoidModel.java'); s = p.read_text(); i = s.index('\t\tpublic static synchronized HumanoidModel.ArmPose create('); j = s.index('\n\t\t}\n', i) + 5
p.write_text(s[:i] + '\t\tpublic static HumanoidModel.ArmPose create(String name, boolean twoHanded, IArmPoseTransformer how) {\n\t\t\tthrow new UnsupportedOperationException(name);\n\t\t}\n' + s[j:])
