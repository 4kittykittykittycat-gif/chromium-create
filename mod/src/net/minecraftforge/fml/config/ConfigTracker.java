package net.minecraftforge.fml.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ConfigTracker {
	public static final ConfigTracker INSTANCE = new ConfigTracker();

	private final ConcurrentHashMap<String, ModConfig> byFile = new ConcurrentHashMap<>();
	private final Map<ModConfig.Type, Set<ModConfig>> sets = new EnumMap<>(ModConfig.Type.class);

	private ConfigTracker() {
		for (ModConfig.Type t : ModConfig.Type.values()) {
			this.sets.put(t, new LinkedHashSet<>());
		}
	}

	void trackConfig(ModConfig c) {
		if (this.byFile.putIfAbsent(c.getFileName(), c) != null) {
			throw new IllegalStateException("Two mods want " + c.getFileName());
		}
		this.sets.get(c.getType()).add(c);
	}

	public void loadConfigs(ModConfig.Type type, Path folder) {
		this.sets.get(type).forEach(c -> c.open(folder));
	}

	public void unloadConfigs(ModConfig.Type type, Path folder) {
		this.sets.get(type).forEach(ModConfig::close);
	}

	public void loadDefaultServerConfigs() {
		this.sets.get(ModConfig.Type.SERVER).forEach(c -> {
			CommentedConfig d = CommentedConfig.inMemory();
			c.getSpec().correct(d);
			c.setConfigData(d);
			c.fireEvent(IConfigEvent.loading(c));
		});
	}

	public String getConfigFileName(String mod, ModConfig.Type type) {
		return this.sets.get(type).stream().filter(c -> c.getModId().equals(mod) && c.getFullPath() != null).map(c -> c.getFullPath().toString()).findFirst().orElse(null);
	}

	public Map<ModConfig.Type, Set<ModConfig>> configSets() {
		return this.sets;
	}

	public ConcurrentHashMap<String, ModConfig> fileMap() {
		return this.byFile;
	}
}
