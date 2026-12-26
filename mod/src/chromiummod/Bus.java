package chromiummod;

import java.util.function.Consumer;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;

/** The build turns bus.addListener(X::y) into one of these, with the event's class at the end. */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class Bus {
	/** A listener that knows its event. */
	public record Typed(Consumer to, Class type) implements Consumer {
		@Override
		public void accept(Object e) {
			this.to.accept(e);
		}
	}

	public static Consumer typed(Consumer c, Class type) {
		return new Typed(c, type);
	}

	/** Listeners of the data generator, which only mod authors run. */
	public static void skip(IEventBus b, Consumer c) {
	}

	public static void skip(IEventBus b, EventPriority p, Consumer c) {
	}

	public static void addListener(IEventBus b, Consumer c, Class type) {
		b.addListener(EventPriority.NORMAL, false, type, c);
	}

	public static void addListener(IEventBus b, EventPriority p, Consumer c, Class type) {
		b.addListener(p, false, type, c);
	}

	public static void addListener(IEventBus b, EventPriority p, boolean canceled, Consumer c, Class type) {
		b.addListener(p, canceled, type, c);
	}

	public static void addGenericListener(IEventBus b, Class g, Consumer c, Class type) {
		b.addGenericListener(g, EventPriority.NORMAL, false, type, c);
	}

	public static void addGenericListener(IEventBus b, Class g, EventPriority p, Consumer c, Class type) {
		b.addGenericListener(g, p, false, type, c);
	}

	public static void addGenericListener(IEventBus b, Class g, EventPriority p, boolean canceled, Consumer c, Class type) {
		b.addGenericListener(g, p, canceled, type, c);
	}
}
