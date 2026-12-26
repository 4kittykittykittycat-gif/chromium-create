package net.minecraftforge.fml;

import chromiummod.Mods;
import chromiummod.Side;
import chromiummod.Subscribers;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.eventbus.EventBus;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.IModBusEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.fml.event.lifecycle.FMLDedicatedServerSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.event.lifecycle.InterModProcessEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.registries.GameData;
import net.minecraftforge.registries.ObjectHolderRegistry;
import net.minecraftforge.registries.RegistryManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Forge's steps in Forge's order, one after the other on one thread, for the mods in chromiummod.Mods. */
public class ModLoader {
	private static final Logger LOGGER = LoggerFactory.getLogger("ModLoader");
	private static ModLoader instance;

	private final List<ModLoadingWarning> warnings = new ArrayList<>();
	private final Set<String> done = new HashSet<>();
	private boolean valid = true;

	public static ModLoader get() {
		return instance == null ? instance = new ModLoader() : instance;
	}

	private void step(String name, Runnable r) {
		long t = System.currentTimeMillis();
		try {
			r.run();
		} catch (Throwable e) {
			this.valid = false;
			LOGGER.error("Loading the mods stopped at {}", name, e);
			ModContainer c = ModLoadingContext.get().getActiveContainer();
			throw new LoadingFailedException(List.of(new ModLoadingException(c.getModInfo(), c.getCurrentState(), "fml.modloading.failedtoprocesswork", e)));
		} finally {
			ModLoadingContext.get().setActiveContainer(null);
		}
		this.done.add(name);
		LOGGER.info("{}: {} ms", name, System.currentTimeMillis() - t);
	}

	/** One event for each mod, then the work the mods put off. */
	private <T extends Event & IModBusEvent> void stage(ModLoadingStage stage, Function<ModContainer, T> event) {
		this.step(stage.name(), () -> {
			ModList.get().forEachModInOrder(c -> {
				ModLoadingContext.get().setActiveContainer(c);
				((Mods.Container) c).stage(stage);
				if (stage == ModLoadingStage.CONSTRUCT) {
					((Mods.Container) c).construct();
					Subscribers.auto(c.getModId(), (EventBus) MinecraftForge.EVENT_BUS, ((Mods.Container) c).bus, Side.dist().isClient());
				}
				c.acceptEvent(event.apply(c));
			});
			ModLoadingContext.get().setActiveContainer(null);
			stage.getDeferredWorkQueue().runTasks();
		});
	}

	public void gatherAndInitializeMods(ModWorkManager.DrivenExecutor sync, Executor parallel, Runnable tick) {
		this.stage(ModLoadingStage.CONSTRUCT, c -> new FMLConstructModEvent(c, ModLoadingStage.CONSTRUCT));
		this.step("CREATE_REGISTRIES", RegistryManager::postNewRegistryEvent);
		this.step("OBJECT_HOLDERS", ObjectHolderRegistry::findObjectHolders);
		this.step("INJECT_CAPABILITIES", () -> CapabilityManager.INSTANCE.injectCapabilities(List.of()));
		this.step("UNFREEZE_DATA", GameData::unfreezeData);
		this.step("LOAD_REGISTRIES", GameData::postRegisterEvents);
	}

	public void loadMods(ModWorkManager.DrivenExecutor sync, Executor parallel, Runnable tick) {
		this.step("CONFIG_LOAD", () -> {
			if (Side.dist().isClient()) {
				ConfigTracker.INSTANCE.loadConfigs(ModConfig.Type.CLIENT, FMLPaths.CONFIGDIR.get());
			}
			ConfigTracker.INSTANCE.loadConfigs(ModConfig.Type.COMMON, FMLPaths.CONFIGDIR.get());
		});
		this.stage(ModLoadingStage.COMMON_SETUP, c -> new FMLCommonSetupEvent(c, ModLoadingStage.COMMON_SETUP));
		if (Side.dist().isClient()) {
			this.stage(ModLoadingStage.SIDED_SETUP, c -> new FMLClientSetupEvent(c, ModLoadingStage.SIDED_SETUP));
		} else {
			this.stage(ModLoadingStage.SIDED_SETUP, c -> new FMLDedicatedServerSetupEvent(c, ModLoadingStage.SIDED_SETUP));
		}
	}

	public void finishMods(ModWorkManager.DrivenExecutor sync, Executor parallel, Runnable tick) {
		this.stage(ModLoadingStage.ENQUEUE_IMC, c -> new InterModEnqueueEvent(c, ModLoadingStage.ENQUEUE_IMC));
		this.stage(ModLoadingStage.PROCESS_IMC, c -> new InterModProcessEvent(c, ModLoadingStage.PROCESS_IMC));
		this.stage(ModLoadingStage.COMPLETE, c -> new FMLLoadCompleteEvent(c, ModLoadingStage.COMPLETE));
		this.step("FREEZE_DATA", GameData::freezeData);
		this.step("NETWORK_LOCK", NetworkRegistry::lock);
	}

	public static boolean isLoadingStateValid() {
		return get().valid;
	}

	public boolean hasCompletedState(String name) {
		return this.done.contains(name);
	}

	public <T extends Event & IModBusEvent> void runEventGenerator(Function<ModContainer, T> g) {
		ModList.get().forEachModInOrder(c -> c.acceptEvent(g.apply(c)));
	}

	public <T extends Event & IModBusEvent> void postEvent(T e) {
		ModList.get().forEachModInOrder(c -> c.acceptEvent(e));
	}

	public <T extends Event & IModBusEvent> T postEventWithReturn(T e) {
		this.postEvent(e);
		return e;
	}

	public <T extends Event & IModBusEvent> void postEventWrapContainerInModOrder(T e) {
		this.postEventWithWrapInModOrder(e, (c, x) -> ModLoadingContext.get().setActiveContainer(c), (c, x) -> ModLoadingContext.get().setActiveContainer(null));
	}

	public <T extends Event & IModBusEvent> void postEventWithWrapInModOrder(T e, BiConsumer<ModContainer, T> pre, BiConsumer<ModContainer, T> post) {
		ModList.get().forEachModInOrder(c -> {
			pre.accept(c, e);
			c.acceptEvent(e);
			post.accept(c, e);
		});
	}

	public List<ModLoadingWarning> getWarnings() {
		return List.copyOf(this.warnings);
	}

	public void addWarning(ModLoadingWarning w) {
		this.warnings.add(w);
	}

	public static boolean isDataGenRunning() {
		return false;
	}
}
