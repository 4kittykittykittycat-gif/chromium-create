package org.apache.logging.log4j;

public final class MarkerManager {
	public static Marker getMarker(String name) {
		return () -> name;
	}
}
