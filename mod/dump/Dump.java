import java.io.*; import java.lang.instrument.*; import java.nio.file.*; import java.security.ProtectionDomain; import java.util.*;
/** Saves every class the way Forge hands it to Java: patches, access transformers, coremods and mixins are all in it. */
public class Dump {
    public static void premain(String a, Instrumentation inst) {
        String[] p = a.split(","); Path out = Path.of(p[0]), list = Path.of(p[1]); int wait = Integer.parseInt(p[2]);
        inst.addTransformer(new ClassFileTransformer() {
            public byte[] transform(ClassLoader l, String n, Class<?> c, ProtectionDomain d, byte[] b) {
                if (l == null || n == null || c != null || !l.getClass().getName().contains("TransformingClassLoader")) return null;
                try { Path f = out.resolve(n + ".class"); Files.createDirectories(f.getParent()); Files.write(f, b); } catch (IOException e) { e.printStackTrace(); }
                return null;
            }
        });
        Thread t = new Thread(() -> {
            try {
                ClassLoader game = null; long end = System.currentTimeMillis() + 900000;
                while (game == null && System.currentTimeMillis() < end) {
                    Thread.sleep(2000);
                    for (Class<?> c : inst.getAllLoadedClasses()) if (c.getName().equals("net.minecraft.client.Minecraft")) game = c.getClassLoader();
                }
                System.out.println("DUMP loader " + game); Thread.sleep(wait * 1000L);
                int ok = 0, bad = 0;
                try (PrintWriter w = new PrintWriter(out.resolve("failed.txt").toFile())) {
                    for (String n : Files.readAllLines(list)) try { Class.forName(n, false, game); ok++; } catch (Throwable e) { bad++; w.println(n + " " + e); }
                }
                System.out.println("DUMP done " + ok + " loaded, " + bad + " failed"); System.out.flush(); Runtime.getRuntime().halt(0);
            } catch (Throwable e) { e.printStackTrace(); Runtime.getRuntime().halt(3); }
        }, "dump");
        t.setDaemon(true); t.start();
    }
}
