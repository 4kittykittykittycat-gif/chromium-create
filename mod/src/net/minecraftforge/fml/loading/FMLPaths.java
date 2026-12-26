package net.minecraftforge.fml.loading;

import java.nio.file.Path;

public enum FMLPaths {
	GAMEDIR(""), MODSDIR("mods"), CONFIGDIR("config"), FMLCONFIG("config/fml.toml");

	private final Path path;

	FMLPaths(String p) {
		this.path = Path.of(p);
	}

	public Path get() {
		return this.path;
	}

	public Path relative() {
		return this.path;
	}
}
