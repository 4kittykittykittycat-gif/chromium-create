package net.minecraftforge.fml.util.thread;

import java.util.concurrent.ThreadFactory;

public final class SidedThreadGroup implements ThreadFactory {
	@Override
	public Thread newThread(Runnable r) {
		return new Thread(r, "Server thread");
	}
}
