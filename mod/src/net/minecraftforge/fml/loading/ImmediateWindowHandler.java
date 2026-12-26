package net.minecraftforge.fml.loading;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.server.packs.resources.ReloadInstance;
import org.lwjgl.glfw.GLFW;

/** Forge opens its own window before the game does. Here the game opens it, as without Forge. */
public class ImmediateWindowHandler {
	public static long setupMinecraftWindow(IntSupplier width, IntSupplier height, Supplier<String> title, LongSupplier monitor) {
		return GLFW.glfwCreateWindow(width.getAsInt(), height.getAsInt(), title.get(), monitor.getAsLong(), 0L);
	}

	public static boolean positionWindow(Optional<Object> monitor, IntConsumer width, IntConsumer height, IntConsumer x, IntConsumer y) {
		return false;
	}

	public static void updateFBSize(IntConsumer width, IntConsumer height) {
	}

	@SuppressWarnings("unchecked")
	public static <T> Supplier<T> loadingOverlay(Supplier<?> mc, Supplier<?> reload, Consumer<Optional<Throwable>> done, boolean fade) {
		return () -> (T) new LoadingOverlay((Minecraft) mc.get(), (ReloadInstance) reload.get(), done, fade);
	}

	public static void renderTick() {
	}

	public static void updateProgress(String message) {
	}

	public static String getGLVersion() {
		return "3.2";
	}
}
