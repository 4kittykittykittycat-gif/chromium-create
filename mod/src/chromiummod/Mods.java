package chromiummod;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraftforge.eventbus.EventBus;
import net.minecraftforge.eventbus.api.BusBuilder;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.config.IConfigEvent;
import net.minecraftforge.fml.event.IModBusEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.forgespi.language.IConfigurable;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.forgespi.language.IModInfo;
import net.minecraftforge.forgespi.language.IModLanguageProvider;
import net.minecraftforge.forgespi.language.ModFileScanData;
import net.minecraftforge.forgespi.locating.ForgeFeature;
import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.forgespi.locating.IModProvider;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

/** The mods in this build. Nothing is searched for: they are written down here. */
public final class Mods {
	public record Def(String id, String name, String version, String license, String about, Supplier<Object> make) {
	}

	/** In the order they load. */
	public static final List<Def> ALL = List.of(
			new Def("minecraft", "Minecraft", "1.20.1", "Mojang Studios, All Rights Reserved", "The game", Object::new),
			new Def("forge", "Forge", "47.4.0", "LGPL v2.1", "Forge, the mod loader Create is made for", () -> new net.minecraftforge.common.ForgeMod(FMLJavaModLoadingContext.get())),
			new Def("flywheel", "Flywheel", "1.0.5", "MIT", "Create's drawing library", dev.engine_room.flywheel.impl.FlywheelForge::new),
			new Def("ponder", "Ponder", "1.0.91", "MIT", "Create's explanations in the game", net.createmod.ponder.ForgePonder::new),
			new Def("create", "Create", "6.0.8", "Code MIT, art All Rights Reserved", "Technology that empowers the player. By simibubi and the Create team", com.simibubi.create.Create::new));

	/** Everything Forge wants to know about one of them. */
	public static final class Info implements IModInfo, IModFileInfo, IModFile, IConfigurable {
		public final Def def;
		private final ArtifactVersion version;

		public Info(Def def) {
			this.def = def;
			this.version = new DefaultArtifactVersion(def.version);
		}

		@Override public IModFileInfo getOwningFile() { return this; }
		@Override public String getModId() { return this.def.id; }
		@Override public String getDisplayName() { return this.def.name; }
		@Override public String getDescription() { return this.def.about; }
		@Override public ArtifactVersion getVersion() { return this.version; }
		@Override public List<? extends IModInfo.ModVersion> getDependencies() { return List.of(); }
		@Override public List<? extends ForgeFeature.Bound> getForgeFeatures() { return List.of(); }
		@Override public String getNamespace() { return this.def.id; }
		@Override public Map<String, Object> getModProperties() { return Map.of(); }
		@Override public Optional<java.net.URL> getUpdateURL() { return Optional.empty(); }
		@Override public Optional<java.net.URL> getModURL() { return Optional.empty(); }
		@Override public Optional<String> getLogoFile() { return Optional.empty(); }
		@Override public boolean getLogoBlur() { return true; }
		@Override public IConfigurable getConfig() { return this; }
		@Override public <T> Optional<T> getConfigElement(String... key) { return Optional.empty(); }
		@Override public List<? extends IConfigurable> getConfigList(String... key) { return List.of(); }
		@Override public List<IModInfo> getMods() { return List.of(this); }
		@Override public List<IModInfo> getModInfos() { return List.of(this); }
		@Override public List<IModFileInfo.LanguageSpec> requiredLanguageLoaders() { return List.of(new IModFileInfo.LanguageSpec(this.def.id.equals("minecraft") ? "minecraft" : "javafml", null)); }
		@Override public boolean showAsResourcePack() { return false; }
		@Override public Map<String, Object> getFileProperties() { return Map.of(); }
		@Override public String getLicense() { return this.def.license; }
		@Override public String moduleName() { return this.def.id; }
		@Override public String versionString() { return this.def.version; }
		@Override public List<String> usesServices() { return List.of(); }
		@Override public IModFile getFile() { return this; }
		@Override public List<IModLanguageProvider> getLoaders() { return List.of(); }
		@Override public Path findResource(String... path) { return Path.of("mods", path); }
		@Override public Supplier<Map<String, Object>> getSubstitutionMap() { return Map::of; }
		@Override public IModFile.Type getType() { return IModFile.Type.MOD; }
		@Override public Path getFilePath() { return Path.of("mods", this.def.id + ".jar"); }
		@Override public cpw.mods.jarhandling.SecureJar getSecureJar() { return null; }
		@Override public void setSecurityStatus(cpw.mods.jarhandling.SecureJar.Status s) { }
		@Override public ModFileScanData getScanResult() { return new ModFileScanData(); }
		@Override public String getFileName() { return this.def.id + ".jar"; }
		@Override public IModProvider getProvider() { return null; }
		@Override public IModFileInfo getModFileInfo() { return this; }
	}

	public static final class Container extends ModContainer {
		public final EventBus bus = (EventBus) BusBuilder.builder().setTrackPhases(false).build();
		private Object mod;

		public Container(Info info) {
			super(info);
			FMLJavaModLoadingContext context = new FMLJavaModLoadingContext(this);
			this.contextExtension = () -> context;
			if (info.getModId().equals("flywheel")) { // as in its mods.toml: servers don't need it
				this.registerExtensionPoint(net.minecraftforge.fml.IExtensionPoint.DisplayTest.class, () -> new net.minecraftforge.fml.IExtensionPoint.DisplayTest(
						() -> net.minecraftforge.fml.IExtensionPoint.DisplayTest.IGNORESERVERONLY, (version, fromServer) -> true));
			}
			this.configHandler = Optional.of(e -> this.bus.post((net.minecraftforge.eventbus.api.Event) e.self()));
		}

		public void construct() {
			this.mod = ((Info) this.modInfo).def.make.get();
		}

		public void stage(net.minecraftforge.fml.ModLoadingStage s) {
			this.modLoadingStage = s;
		}

		@Override
		public boolean matches(Object o) {
			return o == this.mod;
		}

		@Override
		public Object getMod() {
			return this.mod;
		}

		@Override
		public <T extends net.minecraftforge.eventbus.api.Event & IModBusEvent> void acceptEvent(T e) {
			this.bus.post(e);
		}
	}
}
