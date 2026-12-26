package net.minecraftforge.fml;

import java.util.function.BiPredicate;
import java.util.function.Supplier;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;

public class ModLoadingContext {
	private static final ModLoadingContext CURRENT = new ModLoadingContext();

	private ModContainer active;
	private Object extension;

	public static ModLoadingContext get() {
		return CURRENT;
	}

	protected final void setActive(ModContainer c) {
		this.active = c;
	}

	public void setActiveContainer(ModContainer c) {
		this.active = c;
		this.extension = c == null || c.contextExtension == null ? null : c.contextExtension.get();
	}

	public ModContainer getActiveContainer() {
		return this.active == null ? ModList.get().getModContainerById("minecraft").orElseThrow() : this.active;
	}

	public String getActiveNamespace() {
		return this.active == null ? "minecraft" : this.active.getNamespace();
	}

	public ModContainer getContainer() {
		return this.getActiveContainer();
	}

	public <T extends Record & IExtensionPoint<T>> void registerExtensionPoint(Class<? extends IExtensionPoint<T>> point, Supplier<T> extension) {
		this.getContainer().registerExtensionPoint(point, extension);
	}

	public void registerDisplayTest(IExtensionPoint.DisplayTest test) {
		this.getContainer().registerDisplayTest(() -> test);
	}

	public void registerDisplayTest(Supplier<IExtensionPoint.DisplayTest> test) {
		this.getContainer().registerDisplayTest(test);
	}

	public void registerDisplayTest(String version, BiPredicate<String, Boolean> test) {
		this.getContainer().registerDisplayTest(new IExtensionPoint.DisplayTest(version, test));
	}

	public void registerDisplayTest(Supplier<String> version, BiPredicate<String, Boolean> test) {
		this.getContainer().registerDisplayTest(new IExtensionPoint.DisplayTest(version, test));
	}

	public void registerConfig(ModConfig.Type type, IConfigSpec<?> spec) {
		if (!spec.isEmpty()) {
			this.getContainer().addConfig(new ModConfig(type, spec, this.getContainer()));
		}
	}

	public void registerConfig(ModConfig.Type type, IConfigSpec<?> spec, String file) {
		if (!spec.isEmpty()) {
			this.getContainer().addConfig(new ModConfig(type, spec, this.getContainer(), file));
		}
	}

	@SuppressWarnings("unchecked")
	public <T> T extension() {
		return (T) this.extension;
	}
}
