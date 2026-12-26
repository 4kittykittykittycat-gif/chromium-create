package dev.engine_room.flywheel.backend.compile;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

/** Flywheel's shaders are only for the backends that are not in this build. */
public final class FlwProgramsReloader implements ResourceManagerReloadListener {
	public static final FlwProgramsReloader INSTANCE = new FlwProgramsReloader();

	@Override
	public void onResourceManagerReload(ResourceManager manager) {
	}
}
