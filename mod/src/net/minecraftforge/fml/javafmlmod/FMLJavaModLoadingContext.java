package net.minecraftforge.fml.javafmlmod;

import chromiummod.Mods;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;

public class FMLJavaModLoadingContext extends ModLoadingContext {
	private final Mods.Container container;

	public FMLJavaModLoadingContext(Mods.Container container) {
		this.container = container;
		this.setActive(container);
	}

	public IEventBus getModEventBus() {
		return this.container.bus;
	}

	public static FMLJavaModLoadingContext get() {
		return ModLoadingContext.get().extension();
	}
}
