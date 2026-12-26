package net.createmod.catnip.platform;

import net.createmod.catnip.platform.services.ModFluidHelper;
import net.createmod.catnip.platform.services.ModHooksHelper;
import net.createmod.catnip.platform.services.NetworkHelper;
import net.createmod.catnip.platform.services.PlatformHelper;
import net.createmod.catnip.platform.services.RegisteredObjectsHelper;
import net.createmod.catnip.render.FluidRenderHelper;

public class CatnipServices {
	public static final PlatformHelper PLATFORM = new ForgePlatformHelper();
	public static final ModFluidHelper<?> FLUID_HELPER = new ForgeFluidHelper();
	public static final FluidRenderHelper<?> FLUID_RENDERER = new FluidRenderHelper();
	public static final ModHooksHelper HOOKS = new ForgeHooksHelper();
	public static final RegisteredObjectsHelper<?> REGISTRIES = new ForgeRegisteredObjectsHelper();
	public static final NetworkHelper NETWORK = new ForgeNetworkHelper();
}
