package net.minecraftforge.eventbus.api;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraftforge.eventbus.ListenerList;

/** One list per event class, made from the class above it. Forge's own version builds an event by reflection to find it. */
public class EventListenerHelper {
	private static final Map<Class<?>, ListenerList> LISTS = new IdentityHashMap<>();

	public static synchronized ListenerList getListenerList(Class<?> type) {
		ListenerList list = LISTS.get(type);
		if (list == null) {
			list = type == Event.class ? new ListenerList() : new ListenerList(getListenerList(type.getSuperclass()));
			LISTS.put(type, list);
		}
		return list;
	}
}
