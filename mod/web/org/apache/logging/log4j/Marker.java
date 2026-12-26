package org.apache.logging.log4j;

public interface Marker {
	String getName();

	default Marker addParents(Marker... parents) {
		return this;
	}

	default Marker setParents(Marker... parents) {
		return this;
	}
}
