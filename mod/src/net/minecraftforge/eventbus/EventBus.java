package net.minecraftforge.eventbus;

import chromiummod.Subscribers;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventListenerHelper;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.GenericEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.IEventBusInvokeDispatcher;
import net.minecraftforge.eventbus.api.IEventExceptionHandler;
import net.minecraftforge.eventbus.api.IEventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Forge's event bus without its reflection. Which event a listener wants is written into the call at build time
 * (mod/Weave.java), and so is the list of methods with @SubscribeEvent (chromiummod.Subscribers).
 */
public class EventBus implements IEventBus {
	private static final Logger LOGGER = LoggerFactory.getLogger("EventBus");
	private static int nextId;

	private final int id = nextId++;
	private final Map<Object, List<IEventListener>> listeners = new IdentityHashMap<>();
	private final IEventExceptionHandler handler;
	private final boolean trackPhases;
	private boolean shutdown;

	public EventBus(BusBuilderImpl b) {
		ListenerList.resize(this.id + 1);
		this.handler = b.exceptionHandler;
		this.trackPhases = b.trackPhases;
		this.shutdown = b.startShutdown;
	}

	@Override
	public void register(Object target) {
		if (!this.listeners.containsKey(target) && !Subscribers.register(this, target)) {
			LOGGER.debug("{} has no listeners", target);
		}
	}

	/** Called by the list that is made at build time. */
	public void listen(Object target, Class<?> type, EventPriority priority, boolean canceledToo, Class<?> generic, IEventListener l) {
		Predicate<Event> f = filter(canceledToo, generic);
		this.add(target, type, e -> {
			if (f.test(e)) {
				l.invoke(e);
			}
		}, priority);
	}

	private static Predicate<Event> filter(boolean canceledToo, Class<?> generic) {
		return e -> (canceledToo || !e.isCanceled()) && (generic == null || ((GenericEvent<?>) e).getGenericType() == generic);
	}

	@SuppressWarnings("unchecked")
	private void add(EventPriority priority, boolean canceledToo, Class<?> generic, Class<?> type, Consumer<?> c) {
		Predicate<Event> f = filter(canceledToo, generic);
		Consumer<Event> to = (Consumer<Event>) c;
		this.add(c, type, e -> {
			if (f.test(e)) {
				to.accept(e);
			}
		}, priority);
	}

	private synchronized void add(Object target, Class<?> type, IEventListener l, EventPriority priority) {
		EventListenerHelper.getListenerList(type).register(this.id, priority, l);
		this.listeners.computeIfAbsent(target, k -> new ArrayList<>()).add(l);
	}

	private static Class<?> type(Object c) {
		if (c instanceof chromiummod.Bus.Typed t) {
			return t.type();
		}
		throw new IllegalStateException("The build didn't write down which event this listener wants: " + c.getClass().getName());
	}

	@Override
	public <T extends Event> void addListener(Consumer<T> c) {
		this.add(EventPriority.NORMAL, false, null, type(c), c);
	}

	@Override
	public <T extends Event> void addListener(EventPriority p, Consumer<T> c) {
		this.add(p, false, null, type(c), c);
	}

	@Override
	public <T extends Event> void addListener(EventPriority p, boolean canceledToo, Consumer<T> c) {
		this.add(p, canceledToo, null, type(c), c);
	}

	@Override
	public <T extends Event> void addListener(EventPriority p, boolean canceledToo, Class<T> type, Consumer<T> c) {
		this.add(p, canceledToo, null, type, c);
	}

	@Override
	public <T extends GenericEvent<? extends F>, F> void addGenericListener(Class<F> generic, Consumer<T> c) {
		this.add(EventPriority.NORMAL, false, generic, type(c), c);
	}

	@Override
	public <T extends GenericEvent<? extends F>, F> void addGenericListener(Class<F> generic, EventPriority p, Consumer<T> c) {
		this.add(p, false, generic, type(c), c);
	}

	@Override
	public <T extends GenericEvent<? extends F>, F> void addGenericListener(Class<F> generic, EventPriority p, boolean canceledToo, Consumer<T> c) {
		this.add(p, canceledToo, generic, type(c), c);
	}

	@Override
	public <T extends GenericEvent<? extends F>, F> void addGenericListener(Class<F> generic, EventPriority p, boolean canceledToo, Class<T> type, Consumer<T> c) {
		this.add(p, canceledToo, generic, type, c);
	}

	@Override
	public synchronized void unregister(Object target) {
		List<IEventListener> l = this.listeners.remove(target);
		if (l != null) {
			l.forEach(x -> ListenerList.unregisterAll(this.id, x));
		}
	}

	@Override
	public boolean post(Event event) {
		return this.post(event, IEventListener::invoke);
	}

	@Override
	public boolean post(Event event, IEventBusInvokeDispatcher wrapper) {
		if (this.shutdown) {
			return false;
		}
		IEventListener[] all = event.getListenerList().getListeners(this.id);
		int i = 0;
		try {
			for (; i < all.length; i++) {
				if (this.trackPhases || !(all[i] instanceof EventPriority)) {
					wrapper.invoke(all[i], event);
				}
			}
		} catch (Throwable t) {
			LOGGER.error("Exception caught during firing event {}", event.getClass().getName(), t);
			if (this.handler != null) {
				this.handler.handleException(this, event, all, i, t);
			}
			throw t;
		}
		return event.isCanceled();
	}

	@Override
	public void shutdown() {
		this.shutdown = true;
	}

	@Override
	public void start() {
		this.shutdown = false;
	}
}
