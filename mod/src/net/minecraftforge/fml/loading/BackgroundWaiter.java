package net.minecraftforge.fml.loading;

public class BackgroundWaiter {
	public static void runAndTick(Runnable r, Runnable tick) {
		r.run();
	}
}
