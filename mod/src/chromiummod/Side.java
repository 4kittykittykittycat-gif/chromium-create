package chromiummod;

import net.minecraftforge.api.distmarker.Dist;

/** The game runs twice: the page draws it, a worker runs the world. The worker counts as a server without a screen. */
public final class Side {
	/** Set by the worker before anything of the game starts. */
	public static boolean worker;

	public static Dist dist() {
		return worker ? Dist.DEDICATED_SERVER : Dist.CLIENT;
	}
}
