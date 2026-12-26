package net.minecraftforge.fml.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import net.minecraftforge.fml.ModContainer;
import org.slf4j.LoggerFactory;

/** A mod's settings: kept in memory, read from and written to a normal .toml file. */
public class ModConfig {
	private final Type type;
	private final IConfigSpec<?> spec;
	private final String fileName;
	private final ModContainer container;
	private CommentedConfig data;
	private Path file;

	public ModConfig(Type type, IConfigSpec<?> spec, ModContainer container, String fileName) {
		this.type = type;
		this.spec = spec;
		this.fileName = fileName;
		this.container = container;
		ConfigTracker.INSTANCE.trackConfig(this);
	}

	public ModConfig(Type type, IConfigSpec<?> spec, ModContainer container) {
		this(type, spec, container, String.format(Locale.ROOT, "%s-%s.toml", container.getModId(), type.extension()));
	}

	public Type getType() {
		return this.type;
	}

	public String getFileName() {
		return this.fileName;
	}

	@SuppressWarnings("unchecked")
	public <T extends IConfigSpec<T>> IConfigSpec<T> getSpec() {
		return (IConfigSpec<T>) this.spec;
	}

	public String getModId() {
		return this.container.getModId();
	}

	public CommentedConfig getConfigData() {
		return this.data;
	}

	void open(Path folder) {
		this.file = folder.resolve(this.fileName);
		CommentedConfig c = null;
		try {
			if (Files.isRegularFile(this.file)) {
				c = TomlFormat.instance().createParser().parse(new StringReader(new String(Files.readAllBytes(this.file), StandardCharsets.UTF_8)));
			}
		} catch (Exception e) {
			LoggerFactory.getLogger("Config").warn("{} is damaged, starting with the normal settings", this.fileName, e);
		}
		if (c == null) {
			c = CommentedConfig.inMemory();
		}
		this.spec.correct(c); // quietly: Forge writes a line for every new setting
		this.setConfigData(c);
		this.fireEvent(IConfigEvent.loading(this));
		this.save();
	}

	void close() {
		if (this.data != null) {
			this.save();
			this.fireEvent(IConfigEvent.unloading(this));
			this.setConfigData(null);
		}
	}

	void setConfigData(CommentedConfig c) {
		this.data = c;
		this.spec.acceptConfig(c);
	}

	void fireEvent(IConfigEvent e) {
		this.container.dispatchConfigEvent(e);
	}

	/** ForgeConfigSpec.save() ends here (mod/resolve.py). */
	public static void saved(IConfigSpec<?> spec) {
		for (ModConfig c : ConfigTracker.INSTANCE.fileMap().values()) {
			if (c.spec == spec) {
				c.save();
				c.fireEvent(IConfigEvent.reloading(c));
			}
		}
	}

	public void save() {
		if (this.data == null || this.file == null) {
			return;
		}
		try {
			Path folder = this.file.getParent();
			if (folder != null && !Files.isDirectory(folder)) {
				Files.createDirectories(folder);
			}
			byte[] now = TomlFormat.instance().createWriter().writeToString(this.data).getBytes(StandardCharsets.UTF_8);
			if (!Files.isRegularFile(this.file) || !java.util.Arrays.equals(now, Files.readAllBytes(this.file))) {
				Files.write(this.file, now);
			}
		} catch (Exception e) {
			LoggerFactory.getLogger("Config").error("{} could not be saved", this.fileName, e);
		}
	}

	public Path getFullPath() {
		return this.file;
	}

	public void acceptSyncedConfig(byte[] bytes) {
		this.file = null; // the server's settings, they must not be written over ours
		this.setConfigData(TomlFormat.instance().createParser().parse(new ByteArrayInputStream(bytes)));
		this.fireEvent(IConfigEvent.reloading(this));
	}

	public enum Type {
		COMMON, CLIENT, SERVER;

		public String extension() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}
}
