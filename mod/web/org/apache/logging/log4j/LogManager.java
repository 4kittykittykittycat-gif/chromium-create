package org.apache.logging.log4j;

public final class LogManager {
	public static Logger getLogger() {
		return new Logger.Page("Mod");
	}

	public static Logger getLogger(Class<?> c) {
		return new Logger.Page(c.getSimpleName());
	}

	public static Logger getLogger(String name) {
		return new Logger.Page(name);
	}

	public static void shutdown() {
	}
}
