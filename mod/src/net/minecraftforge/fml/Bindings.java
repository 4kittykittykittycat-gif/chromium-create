package net.minecraftforge.fml;

import java.util.function.Supplier;
import net.minecraftforge.common.ForgeI18n;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.config.IConfigEvent;
import net.minecraftforge.fml.event.config.ModConfigEvent;

public class Bindings {
	public static Supplier<IEventBus> getForgeBus() {
		return () -> MinecraftForge.EVENT_BUS;
	}

	public static Supplier<I18NParser> getMessageParser() {
		return () -> new I18NParser() {
			@Override
			public String parseMessage(String text, Object... args) {
				return ForgeI18n.parseMessage(text, args);
			}

			@Override
			public String stripControlCodes(String s) {
				return ForgeI18n.stripControlCodes(s);
			}
		};
	}

	public static Supplier<IConfigEvent.ConfigConfig> getConfigConfiguration() {
		return () -> new IConfigEvent.ConfigConfig(ModConfigEvent.Loading::new, ModConfigEvent.Reloading::new, ModConfigEvent.Unloading::new);
	}
}
