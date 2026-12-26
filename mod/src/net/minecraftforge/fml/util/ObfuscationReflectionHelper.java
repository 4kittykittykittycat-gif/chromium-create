package net.minecraftforge.fml.util;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The private fields Create uses, each one written out (they are public in this build). */
public class ObfuscationReflectionHelper {
	@SuppressWarnings("unchecked")
	public static <T, E> T getPrivateValue(Class<? super E> c, E o, String name) {
		if (o instanceof Gui g && name.equals("toolHighlightTimer")) {
			return (T) (Integer) g.toolHighlightTimer;
		}
		throw new IllegalArgumentException(c.getName() + "." + name);
	}

	@SuppressWarnings("unchecked")
	public static <T, E> void setPrivateValue(Class<? super T> c, T o, E value, String name) {
		if (o instanceof StairBlock s && name.equals("stateSupplier")) {
			s.stateSupplier = (Supplier<BlockState>) value;
		} else if (o instanceof Minecraft m && name.equals("missTime")) {
			m.missTime = (Integer) value;
		} else {
			throw new IllegalArgumentException(c.getName() + "." + name);
		}
	}
}
