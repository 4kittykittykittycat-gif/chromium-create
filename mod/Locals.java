import java.io.*; import java.util.*; import java.util.zip.*; import org.objectweb.asm.*; import org.objectweb.asm.tree.*;
/** Forge's names for locals (p_1_, flag) become the ones prepare_game.py gives vanilla's (v0, v1..), so both sources can be compared. */
public class Locals {
    public static void main(String[] a) throws Exception {
        try (ZipFile in = new ZipFile(a[0]); ZipOutputStream out = new ZipOutputStream(new FileOutputStream(a[1]))) {
            for (var e : Collections.list(in.entries())) {
                ClassNode c = new ClassNode(); new ClassReader(in.getInputStream(e).readAllBytes()).accept(c, 0);
                String pre = "v" + "w".repeat((int) c.name.substring(c.name.lastIndexOf('/') + 1).chars().filter(x -> x == '$').count());
                for (MethodNode m : c.methods) {
                    m.parameters = null; if (m.localVariables == null) continue;
                    List<LocalVariableNode> l = new ArrayList<>(m.localVariables); l.removeIf(v -> v.name.equals("this"));
                    l.sort(Comparator.<LocalVariableNode>comparingInt(v -> m.instructions.indexOf(v.start)).thenComparingInt(v -> v.index));
                    int n = 0; for (var v : l) v.name = pre + n++;
                }
                ClassWriter w = new ClassWriter(0); c.accept(w); out.putNextEntry(new ZipEntry(e.getName())); out.write(w.toByteArray());
            }
        }
    }
}
