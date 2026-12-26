package net.minecraftforge.fml.loading;

import chromiummod.Side;
import net.minecraftforge.api.distmarker.Dist;

public class FMLEnvironment {
	/** Read for the first time after the worker has said what it is. */
	public static final Dist dist = Side.dist();
	public static final String naming = "mojang";
	public static final boolean production = true;
	public static final boolean secureJarsEnabled = false;
}
