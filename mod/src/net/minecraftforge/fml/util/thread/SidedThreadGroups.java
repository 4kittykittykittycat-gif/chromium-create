package net.minecraftforge.fml.util.thread;

/** Browsers have no thread groups. The world's thread has a name that tells it apart (only used by the desktop test). */
public final class SidedThreadGroups {
	public static final SidedThreadGroup CLIENT = new SidedThreadGroup();
	public static final SidedThreadGroup SERVER = new SidedThreadGroup();

	public static boolean isServer(Thread t) {
		return "Server thread".equals(t.getName());
	}
}
