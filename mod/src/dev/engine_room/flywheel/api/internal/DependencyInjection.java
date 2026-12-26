package dev.engine_room.flywheel.api.internal;

public final class DependencyInjection {
	@SuppressWarnings("unchecked")
	public static <T> T load(Class<T> api, String name) {
		return (T) switch (name.substring(name.lastIndexOf('.') + 1)) {
			case "FlwApiLinkImpl" -> new dev.engine_room.flywheel.impl.FlwApiLinkImpl();
			case "FlwBackendXplatImpl" -> new dev.engine_room.flywheel.backend.FlwBackendXplatImpl();
			case "FlwImplXplatImpl" -> new dev.engine_room.flywheel.impl.FlwImplXplatImpl();
			case "FlwLibLinkImpl" -> new dev.engine_room.flywheel.impl.FlwLibLinkImpl();
			case "FlwLibXplatImpl" -> new dev.engine_room.flywheel.impl.FlwLibXplatImpl();
			default -> throw new IllegalArgumentException(name);
		};
	}
}
