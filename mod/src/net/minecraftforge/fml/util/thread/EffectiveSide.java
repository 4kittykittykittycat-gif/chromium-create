package net.minecraftforge.fml.util.thread;

import chromiummod.Side;
import net.minecraftforge.fml.LogicalSide;

/** The page only has the client thread and the worker only the world, so the program itself says which side this is. */
public final class EffectiveSide {
	public static LogicalSide get() {
		if (Side.worker || net.minecraftforge.fml.util.thread.SidedThreadGroups.isServer(Thread.currentThread())) {
			return LogicalSide.SERVER;
		}
		return LogicalSide.CLIENT;
	}
}
