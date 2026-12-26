package chromiummod;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.AssetMapPack;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraftforge.resource.PathPackResources;

/** The files of one mod: "mod-create/assets/..." in the page's file list. */
public final class ModPack extends PathPackResources {
	/** The page's files. The desktop test puts its own here. */
	public static Supplier<Map<String, byte[]>> files = () -> net.lax1dude.eaglercraft.v1_8.minecraft.EaglerHosted.webAssetMapSupplier.get();

	private final AssetMapPack pack;
	private final Map<PackType, Set<String>> names = new java.util.EnumMap<>(PackType.class);

	public ModPack(String id) {
		super("mod:" + id, true, Path.of("mods", id));
		Map<String, byte[]> all = files.get();
		String root = "mod-" + id + "/";
		for (PackType t : PackType.values()) {
			this.names.put(t, new TreeSet<>());
		}
		for (String f : all.keySet()) {
			if (f.startsWith(root)) {
				String[] p = f.split("/", 4);
				if (p.length == 4) {
					for (PackType t : PackType.values()) {
						if (t.getDirectory().equals(p[1])) {
							this.names.get(t).add(p[2]);
						}
					}
				}
			}
		}
		this.pack = new AssetMapPack(null, Set.of(), all, root, "mod:" + id);
	}

	/** One file of a mod, before there is a resource manager. */
	public static byte[] raw(String path) {
		return files.get().get(path);
	}

	@Override
	public IoSupplier<InputStream> getRootResource(String... path) {
		return this.pack.getRootResource(path);
	}

	@Override
	public IoSupplier<InputStream> getResource(PackType type, ResourceLocation id) {
		return this.pack.getResource(type, id);
	}

	@Override
	public void listResources(PackType type, String namespace, String path, ResourceOutput out) {
		this.pack.listResources(type, namespace, path, out);
	}

	@Override
	public Set<String> getNamespaces(PackType type) {
		return this.names.get(type);
	}

	@Override
	public <T> T getMetadataSection(MetadataSectionSerializer<T> s) {
		return this.pack.getMetadataSection(s);
	}

	@Override
	public void close() {
	}
}
