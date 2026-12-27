import java.io.*; import java.nio.file.*; import java.util.*; import java.util.zip.*;
import org.objectweb.asm.*; import org.objectweb.asm.commons.*; import org.objectweb.asm.tree.*;
/**
 * Does at build time what Forge does with reflection while the game starts.
 * Usage: Weave <out.jar> <folder of our own sources> <in.jar>...   (the first jar that has a class wins)
 */
public class Weave implements Opcodes {
    static final String BUS = "net/minecraftforge/eventbus/api/IEventBus", IMPL = "net/minecraftforge/eventbus/EventBus", LIST = "net/minecraftforge/eventbus/ListenerList",
        HELPER = "net/minecraftforge/eventbus/api/EventListenerHelper", PRIO = "net/minecraftforge/eventbus/api/EventPriority", LISTENER = "net/minecraftforge/eventbus/api/IEventListener", SUB = "chromiummod/Subscribers";
    static final Map<String, String> SWAP = Map.of("java/lang/ref/Cleaner", "chromiummod/Cleaner", "java/lang/ref/Cleaner$Cleanable", "chromiummod/Cleaner$Cleanable", "java/awt/geom/Point2D", "chromiummod/Point2D",
        "java/awt/geom/Point2D$Float", "chromiummod/Point2D$Float", "org/objectweb/asm/Type", "chromiummod/AsmType", "java/lang/StackWalker", "chromiummod/StackWalker", "java/lang/StackWalker$Option", "chromiummod/StackWalker$Option");
    /** The answer to "which class called me" */
    static final Map<String, String> CALLER = Map.of("com/simibubi/create/Create", "com/simibubi/create/Create", "net/minecraftforge/registries/DataPackRegistriesHooks", "net/minecraft/core/RegistrySynchronization",
        "net/minecraftforge/server/permission/PermissionAPI", "net/minecraftforge/server/ServerLifecycleHooks");
    /** Events that only exist while developing a mod. */
    static final Set<String> DEV = Set.of("net/minecraftforge/data/event/GatherDataEvent", "net/minecraftforge/event/RegisterGameTestsEvent");
    /** Methods that do nothing here (class or class.method): data generator, other mods' maps, reports about jars. */
    static final Set<String> EMPTY = Set.of("com/tterrag/registrate/AbstractRegistrate.genData", "com/simibubi/create/compat/trainmap/XaeroTrainMap", "com/simibubi/create/compat/trainmap/JourneyTrainMap",
        "com/simibubi/create/compat/trainmap/FTBChunksTrainMap", "net/minecraftforge/logging/CrashReportAnalyser", "net/minecraftforge/gametest/ForgeGameTestHooks", "com/simibubi/create/compat/pojav/PojavChecker", "net/minecraftforge/common/UsernameCache",
        "com/simibubi/create/compat/computercraft/ComputerCraftProxy.registerWithDependency", "com/simibubi/create/compat/computercraft/implementation/ComputerBehaviour", "com/simibubi/create/compat/curios/Curios", "com/simibubi/create/compat/curios/CuriosRenderers",
        "com/simibubi/create/compat/dynamictrees/DynamicTree", "com/simibubi/create/content/logistics/stockTicker/StockKeeperRequestScreen.syncJEI",
        "dev/engine_room/flywheel/impl/compat/EmbeddiumCompat", "dev/engine_room/flywheel/impl/compat/IrisCompat", "dev/engine_room/flywheel/impl/compat/SodiumCompat",
        "com/simibubi/create/content/equipment/armor/TrimmableArmorModelGenerator", "com/simibubi/create/compat/betterend/BetterEndPortalCompat", "dev/engine_room/flywheel/impl/compat/OptifineCompat");
    static final List<String> log = new ArrayList<>();
    record Sub(String owner, MethodNode m, String event, String prio, boolean canceled, String generic) { }
    record Auto(String mod, String owner, boolean client, boolean server, boolean own) { }

    static boolean junk(String n) {
        String s = n.substring(n.lastIndexOf('/') + 1);
        return s.startsWith("__") || s.startsWith("$Proxy") || n.contains("$Proxy") || n.startsWith("org/spongepowered/") && !n.startsWith("org/spongepowered/asm/mixin/injection/callback/") || n.startsWith("META-INF") || n.equals("module-info.class");
    }
    static Object val(AnnotationNode a, String k) { if (a.values != null) for (int i = 0; i < a.values.size(); i += 2) if (a.values.get(i).equals(k)) return a.values.get(i + 1); return null; }
    static AnnotationNode ann(List<AnnotationNode> l, String d) { if (l != null) for (var a : l) if (a.desc.equals(d)) return a; return null; }
    static AbstractInsnNode prev(AbstractInsnNode i) { do i = i.getPrevious(); while (i != null && i.getOpcode() < 0); return i; }
    static void body(MethodNode m, int stack, AbstractInsnNode... is) { m.instructions = new InsnList(); for (var i : is) m.instructions.add(i); m.tryCatchBlocks.clear(); m.localVariables = null; m.maxStack = stack; m.maxLocals = Math.max(m.maxLocals, 6); }
    static void zero(MethodNode m) {
        Type r = Type.getReturnType(m.desc); List<AbstractInsnNode> l = new ArrayList<>();
        if (r.getSort() == Type.VOID) l.add(new InsnNode(RETURN));
        else {
            if (r.getDescriptor().equals("Ljava/lang/String;")) l.add(new LdcInsnNode("")); else if (r.getDescriptor().equals("Ljava/util/Optional;")) l.add(new MethodInsnNode(INVOKESTATIC, "java/util/Optional", "empty", "()Ljava/util/Optional;"));
            else l.add(new InsnNode(switch (r.getSort()) { case Type.LONG -> LCONST_0; case Type.FLOAT -> FCONST_0; case Type.DOUBLE -> DCONST_0; case Type.OBJECT, Type.ARRAY -> ACONST_NULL; default -> ICONST_0; }));
            l.add(new InsnNode(r.getOpcode(IRETURN)));
        }
        body(m, 2, l.toArray(AbstractInsnNode[]::new));
    }

    public static void main(String[] a) throws Exception {
        Path src = Path.of(a[1]); Set<String> own = new HashSet<>();
        try (var s = Files.walk(src)) { s.filter(f -> f.toString().endsWith(".java")).forEach(f -> own.add(src.relativize(f).toString().replace(".java", ""))); }
        Set<String> evs = new HashSet<>(); // every event class: Forge gave them a LISTENER_LIST
        for (int j = 2; j < a.length; j++) try (ZipFile z = new ZipFile(a[j])) { for (var e : Collections.list(z.entries())) if (e.getName().endsWith(".class") && e.getName().contains("Event")) { ClassNode c = new ClassNode(); new ClassReader(z.getInputStream(e).readAllBytes()).accept(c, ClassReader.SKIP_CODE); for (var f : c.fields) if (f.name.equals("LISTENER_LIST")) evs.add(c.name); } }
        List<Sub> subs = new ArrayList<>(); List<Auto> autos = new ArrayList<>(); Set<String> seen = new HashSet<>(); int n = 0, sites = 0;
        try (ZipOutputStream out = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(a[0])))) {
            out.setLevel(1);
            for (int j = 2; j < a.length; j++) try (ZipFile z = new ZipFile(a[j])) {
                for (var e : Collections.list(z.entries())) {
                    String f = e.getName(); if (!f.endsWith(".class") || junk(f) || !seen.add(f)) continue;
                    String nm = f.substring(0, f.length() - 6); if (own.contains(nm.split("\\$")[0])) continue;
                    byte[] raw = z.getInputStream(e).readAllBytes(); ClassNode c = new ClassNode();
                    boolean swap = !nm.startsWith("cpw/") && !nm.startsWith("net/minecraftforge/eventbus/") && (!nm.startsWith("net/minecraftforge/forgespi") || nm.startsWith("net/minecraftforge/forgespi/language/ModFileScanData"));
                    new ClassReader(raw).accept(swap ? new ClassRemapper(c, new SimpleRemapper(SWAP)) : c, 0);
                    strip(c); sites += events(c, evs); empty(c); special(c); subscribers(c, subs, autos);
                    ClassWriter w = new ClassWriter(0); c.accept(w); out.putNextEntry(new ZipEntry(f)); out.write(w.toByteArray()); n++;
                }
            }
            out.putNextEntry(new ZipEntry(SUB + ".class")); out.write(list(subs, autos));
        }
        log.forEach(System.out::println);
        System.out.println(n + " classes, " + sites + " listeners with their event written down, " + subs.size() + " @SubscribeEvent methods, " + autos.size() + " automatic subscribers");
    }
    static void strip(ClassNode c) {
        List<List<AnnotationNode>> all = new ArrayList<>(Arrays.asList(c.visibleAnnotations, c.invisibleAnnotations));
        for (var m : c.methods) { all.add(m.visibleAnnotations); all.add(m.invisibleAnnotations); } for (var f : c.fields) { all.add(f.visibleAnnotations); all.add(f.invisibleAnnotations); }
        for (var l : all) if (l != null) l.removeIf(x -> x.desc.contains("spongepowered") || x.desc.contains("mixinextras"));
    }
    static int events(ClassNode c, Set<String> evs) {
        int n = 0;
        for (MethodNode m : c.methods) for (AbstractInsnNode i : m.instructions.toArray()) {
            // LISTENER_LIST = new ListenerList(getListenerList(X.class.getSuperclass()))  ->  LISTENER_LIST = getListenerList(X.class), the same list a listener finds by class
            if (i instanceof MethodInsnNode s && s.owner.equals(LIST) && s.name.equals("<init>") && m.name.equals("<clinit>") && i.getNext() instanceof FieldInsnNode p && p.name.equals("LISTENER_LIST")) {
                AbstractInsnNode q = i; while (q.getOpcode() != NEW || !((TypeInsnNode) q).desc.equals(LIST)) { AbstractInsnNode b = q.getPrevious(); m.instructions.remove(q); q = b; } m.instructions.remove(q);
                m.instructions.insertBefore(p, new LdcInsnNode(Type.getObjectType(c.name))); m.instructions.insertBefore(p, new MethodInsnNode(INVOKESTATIC, HELPER, "getListenerList", "(Ljava/lang/Class;)L" + LIST + ";"));
                m.maxStack = Math.max(m.maxStack, 2);
            }
            if (i instanceof MethodInsnNode s && (s.owner.equals(BUS) || s.owner.equals(IMPL)) && (s.name.equals("addListener") || s.name.equals("addGenericListener")) && !c.name.startsWith("net/minecraftforge/eventbus/")) {
                Type[] t = Type.getArgumentTypes(s.desc); int types = (int) Arrays.stream(t).filter(x -> x.getDescriptor().equals("Ljava/lang/Class;")).count();
                if (types == (s.name.equals("addListener") ? 1 : 2)) continue;
                if (!(prev(i) instanceof InvokeDynamicInsnNode d) || !d.desc.endsWith(")Ljava/util/function/Consumer;")) { log.add("event known at run time: " + c.name + "." + m.name); continue; }
                String ev = ((Type) d.bsmArgs[2]).getArgumentTypes()[0].getInternalName(); n++;
                if (DEV.contains(ev)) {
                    for (Type x : Type.getArgumentTypes(d.desc)) m.instructions.insertBefore(d, new InsnNode(x.getSize() == 2 ? POP2 : POP));
                    m.instructions.set(d, new InsnNode(ACONST_NULL)); m.instructions.set(s, new MethodInsnNode(INVOKESTATIC, "chromiummod/Bus", "skip", "(L" + BUS + ";" + s.desc.substring(1))); continue;
                }
                m.instructions.insertBefore(i, new LdcInsnNode(Type.getObjectType(ev)));
                m.instructions.set(s, new MethodInsnNode(INVOKESTATIC, "chromiummod/Bus", s.name, "(L" + BUS + ";" + s.desc.substring(1).replace(")V", "Ljava/lang/Class;)V"))); m.maxStack++;
            }
        }
        // listeners that go through a variable or a method of Forge's network code first carry their event with them
        for (MethodNode m : c.methods) for (AbstractInsnNode i : m.instructions.toArray()) if (i instanceof InvokeDynamicInsnNode d && d.desc.endsWith(")Ljava/util/function/Consumer;") && d.bsmArgs.length > 2 && d.bsmArgs[2] instanceof Type t && t.getSort() == Type.METHOD && evs.contains(t.getArgumentTypes()[0].getInternalName())) {
            AbstractInsnNode x = i.getNext(); while (x != null && x.getOpcode() < 0) x = x.getNext(); if (x instanceof LdcInsnNode) continue; // done above
            m.instructions.insert(i, new MethodInsnNode(INVOKESTATIC, "chromiummod/Bus", "typed", "(Ljava/util/function/Consumer;Ljava/lang/Class;)Ljava/util/function/Consumer;")); m.instructions.insert(i, new LdcInsnNode(t.getArgumentTypes()[0])); m.maxStack++;
        }
        return n;
    }
    static void empty(ClassNode c) {
        for (MethodNode m : c.methods) if ((EMPTY.contains(c.name) || EMPTY.contains(c.name + "." + m.name)) && !m.name.startsWith("<") && (m.access & (ACC_ABSTRACT | ACC_NATIVE)) == 0) zero(m);
        if (EMPTY.contains(c.name)) for (MethodNode m : c.methods) if (m.name.equals("<clinit>")) zero(m);
    }
    static MethodNode find(ClassNode c, String n, String d) { for (var m : c.methods) if (m.name.equals(n) && (d == null || m.desc.equals(d))) return m; throw new IllegalStateException("gone: " + c.name + "." + n + (d == null ? "" : d)); }
    /** "state::getValue" as a yes/no question: Java writes the cast from Comparable to Boolean itself, TeaVM doesn't. Here it is a method. */
    static void casts(ClassNode c) {
        List<MethodNode> more = new ArrayList<>();
        for (MethodNode m : c.methods) for (AbstractInsnNode i : m.instructions.toArray()) if (i instanceof InvokeDynamicInsnNode d && d.bsm.getOwner().endsWith("LambdaMetafactory") && d.bsmArgs[1] instanceof Handle h && d.bsmArgs[2] instanceof Type t
                && t.getReturnType().getSort() == Type.BOOLEAN && Type.getReturnType(h.getDesc()).getSort() == Type.OBJECT && !Set.of("java/lang/Boolean", "java/lang/Object").contains(Type.getReturnType(h.getDesc()).getInternalName())) {
            List<Type> in = new ArrayList<>(List.of(Type.getArgumentTypes(d.desc))); in.addAll(List.of(t.getArgumentTypes()));
            boolean st = h.getTag() == H_INVOKESTATIC, itf = h.isInterface(); String desc = Type.getMethodDescriptor(Type.BOOLEAN_TYPE, in.toArray(Type[]::new));
            MethodNode x = new MethodNode(ACC_PUBLIC | ACC_STATIC | ACC_SYNTHETIC, "cast$" + more.size(), desc, null, null); int at = 0;
            for (Type a : in) { x.instructions.add(new VarInsnNode(a.getOpcode(ILOAD), at)); at += a.getSize(); }
            x.instructions.add(new MethodInsnNode(st ? INVOKESTATIC : itf ? INVOKEINTERFACE : INVOKEVIRTUAL, h.getOwner(), h.getName(), h.getDesc(), itf));
            x.instructions.add(new TypeInsnNode(CHECKCAST, "java/lang/Boolean")); x.instructions.add(new MethodInsnNode(INVOKEVIRTUAL, "java/lang/Boolean", "booleanValue", "()Z")); x.instructions.add(new InsnNode(IRETURN));
            x.maxStack = at + 1; x.maxLocals = at; more.add(x); d.bsmArgs[1] = new Handle(H_INVOKESTATIC, c.name, x.name, desc, (c.access & ACC_INTERFACE) != 0); log.add("a cast of its own in " + c.name + "." + m.name);
        }
        c.methods.addAll(more);
    }
    static void special(ClassNode c) {
        casts(c);
        String caller = CALLER.get(c.name);
        for (MethodNode m : c.methods) for (AbstractInsnNode i : m.instructions.toArray()) if (i instanceof MethodInsnNode s && s.owner.equals("chromiummod/StackWalker") && s.name.equals("getCallerClass")) {
            if (caller == null) throw new IllegalStateException("caller of " + c.name); m.instructions.insertBefore(i, new InsnNode(POP)); m.instructions.set(i, new LdcInsnNode(Type.getObjectType(caller)));
        }
        for (MethodNode m : c.methods) for (AbstractInsnNode i : m.instructions.toArray()) if (i instanceof MethodInsnNode s) {
            if (s.name.equals("isMemoryConnection") && c.name.startsWith("net/minecraftforge/")) m.instructions.set(i, new MethodInsnNode(INVOKESTATIC, "chromiummod/Side", "together", "(Lnet/minecraft/network/Connection;)Z"));
            if (s.name.equals("parallelStream")) s.name = "stream"; // one thread
            if (s.name.equals("compareAndExchangeRelease")) m.instructions.set(i, new MethodInsnNode(INVOKESTATIC, "chromiummod/Bus", "exchange", "(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"));
        }
        if (c.name.equals("net/minecraftforge/server/ServerLifecycleHooks")) for (MethodNode m : c.methods) for (AbstractInsnNode i : m.instructions) if (i instanceof LdcInsnNode l && l.cst instanceof String t && t.startsWith("This server has mods that require Forge"))
            l.cst = "This realm needs the Create mod. Join it with Eaglercraft Online 1.20.1 Create.";
        // the list of mods wants Forge's own class for a mod's file, only to show the licence
        if (c.name.equals("net/minecraftforge/client/gui/ModListScreen")) for (MethodNode m : c.methods) for (AbstractInsnNode i : m.instructions.toArray()) {
            String MFI = "net/minecraftforge/fml/loading/moddiscovery/ModFileInfo", API = "net/minecraftforge/forgespi/language/IModFileInfo";
            if (i instanceof TypeInsnNode t && t.desc.equals(MFI)) t.desc = API;
            if (i instanceof FieldInsnNode f && f.getOpcode() == PUTFIELD && f.name.equals("openModsFolderButton")) { // a page has no such folder
                InsnList off = new InsnList(); off.add(new VarInsnNode(ALOAD, 0)); off.add(new FieldInsnNode(GETFIELD, f.owner, f.name, f.desc)); off.add(new InsnNode(ICONST_0));
                off.add(new FieldInsnNode(PUTFIELD, "net/minecraft/client/gui/components/AbstractWidget", "visible", "Z")); m.instructions.insert(i, off); m.maxStack = Math.max(m.maxStack, 2);
            }
            if (i instanceof MethodInsnNode s && s.owner.equals(MFI)) m.instructions.set(i, new MethodInsnNode(INVOKEINTERFACE, API, s.name, s.desc, true));
        }
        // a third of a tick goes into the exact edge between biomes, only for the few specks in the Nether's air. The nearest one will do
        if (c.name.equals("net/minecraft/client/multiplayer/ClientLevel")) for (MethodNode m : c.methods) if (m.name.equals("doAnimateTick")) for (AbstractInsnNode i : m.instructions.toArray()) if (i instanceof MethodInsnNode s && s.name.equals("getBiome"))
            m.instructions.set(i, new MethodInsnNode(INVOKESTATIC, "chromiummod/Bus", "biomeNear", "(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;"));
        // TeaVM's search patterns have no names for groups: numbers instead
        if (c.name.equals("net/minecraftforge/client/model/geometry/UnbakedGeometryHelper")) for (MethodNode m : c.methods) for (AbstractInsnNode i : m.instructions.toArray()) {
            if (i instanceof LdcInsnNode l && l.cst instanceof String t && t.contains("(?<namespace>")) l.cst = t.replace("(?<namespace>", "(").replace("(?<path>", "(");
            if (i instanceof LdcInsnNode l && ("namespace".equals(l.cst) || "path".equals(l.cst)) && i.getNext() instanceof MethodInsnNode n && n.name.equals("group")) {
                m.instructions.set(i, new InsnNode("path".equals(l.cst) ? ICONST_2 : ICONST_1)); n.desc = "(I)Ljava/lang/String;";
            }
        }
        String HOOKS = "net/minecraftforge/client/ForgeHooksClient";
        if (c.name.equals("net/minecraft/world/level/block/state/BlockBehaviour$BlockStateBase")) c.fields.add(new FieldNode(ACC_PUBLIC, "eoSolid", "I", null, null));
        if (c.name.equals(HOOKS)) {
            body(find(c, "isBlockInSolidLayer", null), 1, new VarInsnNode(ALOAD, 0), new MethodInsnNode(INVOKESTATIC, "chromiummod/Solid", "is", "(Lnet/minecraft/world/level/block/state/BlockState;)Z"), new InsnNode(IRETURN));
            find(c, "onModelBake", null).instructions.insert(new MethodInsnNode(INVOKESTATIC, "chromiummod/Solid", "reset", "()V"));
        }
        // our pause menu has no "Give Feedback" row, where Create puts its button: next to "Options..." then
        if (c.name.equals("com/simibubi/create/infrastructure/gui/OpenCreateMenuButton$MenuRows")) for (MethodNode m : c.methods) for (AbstractInsnNode i : m.instructions) if (i instanceof LdcInsnNode l && "menu.sendFeedback".equals(l.cst)) l.cst = "menu.options";
        // the diving helmet asks "can this Forge refill air" with a method handle. This Forge can.
        if (c.name.equals("com/simibubi/create/content/equipment/armor/DivingHelmetItem")) for (MethodNode m : c.methods) for (AbstractInsnNode i : m.instructions.toArray()) {
            if (i instanceof MethodInsnNode s && s.name.equals("findVirtual")) m.instructions.set(i, new MethodInsnNode(INVOKESTATIC, "chromiummod/Bus", "none", "(Ljava/lang/Object;Ljava/lang/Class;Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/invoke/MethodHandle;"));
            if (i instanceof MethodInsnNode s && s.name.equals("invokeExact")) m.instructions.set(i, new MethodInsnNode(INVOKESTATIC, "chromiummod/Bus", "refillAir", "(Ljava/lang/Object;Lnet/minecraftforge/event/entity/living/LivingBreatheEvent;Z)V"));
            if (i instanceof FieldInsnNode f && f.getOpcode() == GETSTATIC && f.name.equals("setCanRefillAirHandle")) m.instructions.set(i, new LdcInsnNode(""));
        }
        String RO = "net/minecraftforge/registries/RegistryObject", RE = "com/tterrag/registrate/util/entry/RegistryEntry", ONE = "com/tterrag/registrate/util/OneTimeEventReceiver", SPEC = "net/minecraftforge/common/ForgeConfigSpec";
        if (c.name.equals(RO)) for (var m : c.methods) if (m.name.equals("empty") || m.name.equals("updateReference")) m.access = m.access & ~(ACC_PRIVATE | ACC_PROTECTED) | ACC_PUBLIC;
        if (c.name.equals("net/minecraft/world/level/block/StairBlock")) for (var f : c.fields) if (f.name.equals("stateSupplier")) f.access = ACC_PUBLIC;
        if (c.name.equals(RE)) {
            for (String d : List.of("net/minecraftforge/registries/IForgeRegistry", "net/minecraftforge/registries/RegisterEvent"))
                body(find(c, "updateReference", "(L" + d + ";)V"), 2, new VarInsnNode(ALOAD, 0), new FieldInsnNode(GETFIELD, RE, "delegate", "L" + RO + ";"), new VarInsnNode(ALOAD, 1), new MethodInsnNode(INVOKEVIRTUAL, RO, "updateReference", "(L" + d + ";)V"), new InsnNode(RETURN));
            body(find(c, "<clinit>", null), 4, new TypeInsnNode(NEW, RE), new InsnNode(DUP), new InsnNode(ACONST_NULL), new MethodInsnNode(INVOKESTATIC, RO, "empty", "()L" + RO + ";"),
                new MethodInsnNode(INVOKESPECIAL, RE, "<init>", "(Lcom/tterrag/registrate/AbstractRegistrate;L" + RO + ";)V"), new FieldInsnNode(PUTSTATIC, RE, "EMPTY", "L" + RE + ";"), new InsnNode(RETURN));
        }
        if (c.name.equals(ONE)) {
            body(find(c, "<clinit>", null), 2, new LdcInsnNode(Type.getObjectType(ONE)), new MethodInsnNode(INVOKESTATIC, "org/apache/logging/log4j/LogManager", "getLogger", "(Ljava/lang/Class;)Lorg/apache/logging/log4j/Logger;"),
                new FieldInsnNode(PUTSTATIC, ONE, "log", "Lorg/apache/logging/log4j/Logger;"), new TypeInsnNode(NEW, "java/util/ArrayList"), new InsnNode(DUP), new MethodInsnNode(INVOKESPECIAL, "java/util/ArrayList", "<init>", "()V"),
                new FieldInsnNode(PUTSTATIC, ONE, "toUnregister", "Ljava/util/List;"), new InsnNode(RETURN));
            for (var m : c.methods) for (var i : m.instructions.toArray()) if (i instanceof MethodInsnNode s && s.owner.equals("java/lang/invoke/MethodHandle")) { // never reached: the handle is null now
                for (Type ignored : Type.getArgumentTypes(s.desc)) m.instructions.insertBefore(i, new InsnNode(POP)); m.instructions.insertBefore(i, new InsnNode(POP)); m.instructions.set(i, new InsnNode(ICONST_0));
            }
        }
        if (c.name.equals(SPEC)) body(find(c, "save", "()V"), 1, new VarInsnNode(ALOAD, 0), new MethodInsnNode(INVOKESTATIC, "net/minecraftforge/fml/config/ModConfig", "saved", "(Lnet/minecraftforge/fml/config/IConfigSpec;)V"), new InsnNode(RETURN));
        // "is this mod here" of Flywheel asks a list that we don't have
        if (c.name.equals("dev/engine_room/flywheel/impl/FlwImplXplatImpl")) body(find(c, "isModLoaded", null), 2, new MethodInsnNode(INVOKESTATIC, "net/minecraftforge/fml/ModList", "get", "()Lnet/minecraftforge/fml/ModList;"), new VarInsnNode(ALOAD, 1),
            new MethodInsnNode(INVOKEVIRTUAL, "net/minecraftforge/fml/ModList", "isLoaded", "(Ljava/lang/String;)Z"), new InsnNode(IRETURN));
    }
    static void subscribers(ClassNode c, List<Sub> subs, List<Auto> autos) {
        if (EMPTY.contains(c.name)) return; boolean any = false;
        for (MethodNode m : c.methods) {
            AnnotationNode a = ann(m.visibleAnnotations, "Lnet/minecraftforge/eventbus/api/SubscribeEvent;"); if (a == null) continue;
            String ev = Type.getArgumentTypes(m.desc)[0].getInternalName(); if (DEV.contains(ev)) continue;
            Object p = val(a, "priority"), r = val(a, "receiveCanceled"); String g = null;
            if (m.signature != null) { var x = java.util.regex.Pattern.compile("^\\(L" + java.util.regex.Pattern.quote(ev.replaceAll("\\$.*", "")) + "[^<;]*<L([^<;]+)[;<]").matcher(m.signature); if (x.find()) g = x.group(1); }
            m.access = m.access & ~(ACC_PRIVATE | ACC_PROTECTED) | ACC_PUBLIC; subs.add(new Sub(c.name, m, ev, p == null ? "NORMAL" : ((String[]) p)[1], r != null && (Boolean) r, g)); any = true;
        }
        if (any) c.access |= ACC_PUBLIC;
        AnnotationNode a = ann(c.visibleAnnotations, "Lnet/minecraftforge/fml/common/Mod$EventBusSubscriber;"); if (a == null || !any) { if (a != null) log.add("nothing left to subscribe in " + c.name); return; }
        String mod = (String) val(a, "modid"); if (mod == null || mod.isEmpty()) mod = c.name.startsWith("com/simibubi") ? "create" : c.name.startsWith("net/createmod") ? "ponder" : c.name.startsWith("dev/") ? "flywheel" : "forge";
        List<?> d = (List<?>) val(a, "value"); Object b = val(a, "bus"); boolean cl = d == null, sv = d == null; if (d != null) for (Object x : d) { cl |= ((String[]) x)[1].equals("CLIENT"); sv |= ((String[]) x)[1].equals("DEDICATED_SERVER"); }
        autos.add(new Auto(mod, c.name, cl, sv, b != null && ((String[]) b)[1].equals("MOD")));
    }
    static byte[] list(List<Sub> subs, List<Auto> autos) {
        ClassWriter w = new ClassWriter(ClassWriter.COMPUTE_FRAMES) { protected String getCommonSuperClass(String a, String b) { return "java/lang/Object"; } }; w.visit(V17, ACC_PUBLIC | ACC_FINAL | ACC_SUPER, SUB, null, "java/lang/Object", null);
        Map<String, List<Sub>> by = new LinkedHashMap<>(); for (Sub s : subs) by.computeIfAbsent(s.owner + ((s.m.access & ACC_STATIC) != 0 ? " static" : " object"), k -> new ArrayList<>()).add(s);
        MethodVisitor v = w.visitMethod(ACC_PUBLIC | ACC_STATIC, "register", "(L" + IMPL + ";Ljava/lang/Object;)Z", null, null); v.visitCode(); int id = 0;
        for (var e : by.entrySet()) {
            String o = e.getKey().split(" ")[0]; boolean st = e.getKey().endsWith("static"); Label no = new Label(); v.visitVarInsn(ALOAD, 1);
            if (st) { v.visitLdcInsn(Type.getObjectType(o)); v.visitJumpInsn(IF_ACMPNE, no); } else { v.visitTypeInsn(INSTANCEOF, o); v.visitJumpInsn(IFEQ, no); }
            v.visitVarInsn(ALOAD, 0); v.visitVarInsn(ALOAD, 1); String one = "r" + id++, d = "(L" + IMPL + ";Ljava/lang/Object;)V"; v.visitMethodInsn(INVOKESTATIC, SUB, one, d, false); v.visitInsn(ICONST_1); v.visitInsn(IRETURN); v.visitLabel(no);
            MethodVisitor x = w.visitMethod(ACC_PRIVATE | ACC_STATIC, one, d, null, null); x.visitCode();
            for (Sub s : e.getValue()) {
                x.visitVarInsn(ALOAD, 0); x.visitVarInsn(ALOAD, 1); x.visitLdcInsn(Type.getObjectType(s.event)); x.visitFieldInsn(GETSTATIC, PRIO, s.prio, "L" + PRIO + ";"); x.visitInsn(s.canceled ? ICONST_1 : ICONST_0);
                if (s.generic == null) x.visitInsn(ACONST_NULL); else x.visitLdcInsn(Type.getObjectType(s.generic));
                if (!st) { x.visitVarInsn(ALOAD, 1); x.visitTypeInsn(CHECKCAST, o); }
                x.visitInvokeDynamicInsn("invoke", st ? "()L" + LISTENER + ";" : "(L" + o + ";)L" + LISTENER + ";", new Handle(H_INVOKESTATIC, "java/lang/invoke/LambdaMetafactory", "metafactory",
                    "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;", false),
                    Type.getType("(Lnet/minecraftforge/eventbus/api/Event;)V"), new Handle(st ? H_INVOKESTATIC : H_INVOKEVIRTUAL, o, s.m.name, s.m.desc, false), Type.getType("(L" + s.event + ";)V"));
                x.visitMethodInsn(INVOKEVIRTUAL, IMPL, "listen", "(Ljava/lang/Object;Ljava/lang/Class;L" + PRIO + ";ZLjava/lang/Class;L" + LISTENER + ";)V", false);
            }
            x.visitInsn(RETURN); x.visitMaxs(0, 0); x.visitEnd();
        }
        v.visitInsn(ICONST_0); v.visitInsn(IRETURN); v.visitMaxs(0, 0); v.visitEnd();
        v = w.visitMethod(ACC_PUBLIC | ACC_STATIC, "auto", "(Ljava/lang/String;L" + IMPL + ";L" + IMPL + ";Z)V", null, null); v.visitCode();
        for (Auto s : autos) {
            Label no = new Label(); v.visitLdcInsn(s.mod); v.visitVarInsn(ALOAD, 0); v.visitMethodInsn(INVOKEVIRTUAL, "java/lang/String", "equals", "(Ljava/lang/Object;)Z", false); v.visitJumpInsn(IFEQ, no);
            if (!(s.client && s.server)) { v.visitVarInsn(ILOAD, 3); v.visitJumpInsn(s.client ? IFEQ : IFNE, no); }
            v.visitVarInsn(ALOAD, s.own ? 2 : 1); v.visitLdcInsn(Type.getObjectType(s.owner)); v.visitMethodInsn(INVOKEVIRTUAL, IMPL, "register", "(Ljava/lang/Object;)V", false); v.visitLabel(no);
        }
        v.visitInsn(RETURN); v.visitMaxs(0, 0); v.visitEnd(); w.visitEnd(); return w.toByteArray();
    }
}
