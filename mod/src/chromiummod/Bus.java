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

	/** AtomicReference.compareAndExchange, which TeaVM doesn't have. Returns what was there before. */
	public static Object exchange(java.util.concurrent.atomic.AtomicReference r, Object expected, Object value) {
		Object old = r.get();
		if (old == expected) {
			r.set(value);
		}
		return old;
	}

	public static java.lang.invoke.MethodHandle none(Object lookup, Class c, String name, Object type) {
		return null;
	}

	public static void refillAir(Object unused, net.minecraftforge.event.entity.living.LivingBreatheEvent e, boolean can) {
		e.setCanRefillAir(can);
	}

	public static net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biomeNear(net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos p) {
		return level.getNoiseBiome(p.getX() >> 2, p.getY() >> 2, p.getZ() >> 2);
	}
}
