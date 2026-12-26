package net.minecraftforge.fml;

import chromiummod.Mods;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.forgespi.language.IModInfo;
import net.minecraftforge.forgespi.language.ModFileScanData;
import net.minecraftforge.forgespi.locating.IModFile;

public class ModList {
	private static final ModList INSTANCE = new ModList();

	private final Map<String, ModContainer> mods = new LinkedHashMap<>();
	private final List<IModInfo> infos = new ArrayList<>();

	private ModList() {
		for (Mods.Def d : Mods.ALL) {
			Mods.Info i = new Mods.Info(d);
			this.infos.add(i);
			this.mods.put(d.id(), new Mods.Container(i));
		}
	}

	public static ModList get() {
		return INSTANCE;
	}

	public List<IModFileInfo> getModFiles() {
		return this.infos.stream().map(IModInfo::getOwningFile).toList();
	}

	public IModFileInfo getModFileById(String id) {
		return this.getModContainerById(id).map(c -> c.getModInfo().getOwningFile()).orElse(null);
	}

	public <T> Optional<T> getModObjectById(String id) {
		return this.getModContainerById(id).map(c -> (T) c.getMod());
	}

	public Optional<? extends ModContainer> getModContainerById(String id) {
		return Optional.ofNullable(this.mods.get(id));
	}

	public Optional<? extends ModContainer> getModContainerByObject(Object o) {
		return this.mods.values().stream().filter(c -> c.getMod() == o).findFirst();
	}

	public List<IModInfo> getMods() {
		return this.infos;
	}

	public boolean isLoaded(String id) {
		return this.mods.containsKey(id);
	}

	public int size() {
		return this.mods.size();
	}

	public List<ModFileScanData> getAllScanData() {
		return List.of();
	}

	public void forEachModFile(Consumer<IModFile> c) {
		this.getModFiles().forEach(f -> c.accept(f.getFile()));
	}

	public <T> Stream<T> applyForEachModFile(Function<IModFile, T> f) {
		return this.getModFiles().stream().map(IModFileInfo::getFile).map(f);
	}

	public void forEachModContainer(BiConsumer<String, ModContainer> c) {
		this.mods.forEach(c);
	}

	public void forEachModInOrder(Consumer<ModContainer> c) {
		this.mods.values().forEach(c);
	}

	public <T> Stream<T> applyForEachModContainer(Function<ModContainer, T> f) {
		return this.mods.values().stream().map(f);
	}
}
