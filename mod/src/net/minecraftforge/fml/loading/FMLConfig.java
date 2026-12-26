package net.minecraftforge.fml.loading;

public class FMLConfig {
	public static boolean getBoolConfigValue(ConfigValue v) {
		return false;
	}

	public static String defaultConfigPath() {
		return "defaultconfigs";
	}

	public enum ConfigValue {
		VERSION_CHECK
	}
}
