package net.minecraftforge.fml.loading;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.moddiscovery.ModFileInfo;

public class LoadingModList {
	private static final LoadingModList INSTANCE = new LoadingModList();

	public static LoadingModList get() {
		return INSTANCE;
	}

	/** Only asked "is it there": the others are not in this build, and the ones that are answer with ModList. */
	public ModFileInfo getModFileById(String id) {
		return null;
	}
}
