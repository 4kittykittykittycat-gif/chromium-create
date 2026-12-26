package net.minecraftforge.fml.unsafe;

/** Forge adds values to enums while the game runs and clears what Java remembers of them. Nothing remembers them here. */
public class UnsafeHacks {
	public static <T extends Enum<T>> void cleanEnumCache(Class<T> c) {
	}
}
