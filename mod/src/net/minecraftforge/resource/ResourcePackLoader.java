package net.minecraftforge.resource;

import chromiummod.ModPack;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.forgespi.locating.IModFile;

/** The files of the mods are in the page next to the game's. */
public class ResourcePackLoader {
	private static final Map<IModFile, PathPackResources> PACKS = new LinkedHashMap<>();

	private static List<String> ids() {
		return ModList.get().getMods().stream().map(m -> m.getModId()).filter(m -> !m.equals("minecraft")).toList();
	}

	public static Optional<PathPackResources> getPackFor(String mod) {
		return Optional.ofNullable(ModList.get().getModFileById(mod)).map(f -> PACKS.get(f.getFile()));
	}

	public static void loadResourcePacks(PackRepository repo, Function<Map<IModFile, ? extends PathPackResources>, ? extends RepositorySource> finder) {
		if (PACKS.isEmpty()) {
			for (String id : ids()) {
				IModFileInfo f = ModList.get().getModFileById(id);
				PACKS.put(f.getFile(), new ModPack(id));
			}
		}
		repo.addPackFinder(finder.apply(PACKS));
	}

	public static PathPackResources createPackForMod(IModFileInfo f) {
		return new ModPack(f.getMods().get(0).getModId());
	}

	public static List<String> getPackNames() {
		return ids().stream().map(i -> "mod:" + i).toList();
	}

	public static <V> Comparator<Entry<String, V>> getSorter() {
		List<String> order = new java.util.ArrayList<>(List.of("vanilla", "mod_resources"));
		order.addAll(getPackNames());
		return (a, b) -> {
			int x = order.indexOf(a.getKey()), y = order.indexOf(b.getKey());
			return x == y ? a.getKey().compareTo(b.getKey()) : x < 0 ? 1 : y < 0 ? -1 : y - x;
		};
	}
}
