package net.minecraftforge.fml.loading;

import java.util.Optional;

public class JarVersionLookupHandler {
	public static Optional<String> getImplementationVersion(Class<?> c) {
		return Optional.empty();
	}

	public static Optional<String> getSpecificationVersion(Class<?> c) {
		return Optional.of(c.getSimpleName().equals("MCPVersion") ? "1.20.1" : "47.4");
	}

	public static Optional<String> getImplementationTitle(Class<?> c) {
		return Optional.empty();
	}
}
