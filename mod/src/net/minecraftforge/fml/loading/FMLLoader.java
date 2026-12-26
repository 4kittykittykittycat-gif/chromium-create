package net.minecraftforge.fml.loading;

import java.nio.file.Path;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.targets.CommonLaunchHandler;

public class FMLLoader {
	private static final VersionInfo VERSION = new VersionInfo("47.4.0", "1.20.1", "20230612.114412", "net.minecraftforge");
	private static final CommonLaunchHandler LAUNCH = new CommonLaunchHandler();
	public static Runnable progressWindowTick = () -> {};

	public static Dist getDist() {
		return FMLEnvironment.dist;
	}

	public static boolean isProduction() {
		return true;
	}

	public static CommonLaunchHandler getLaunchHandler() {
		return LAUNCH;
	}

	public static Path getGamePath() {
		return FMLPaths.GAMEDIR.get();
	}

	public static VersionInfo versionInfo() {
		return VERSION;
	}
}
