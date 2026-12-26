package chromiummod;

/** java.lang.ref.Cleaner: only a safety net for things that are also closed by hand, and browsers have none. */
public final class Cleaner {
	public static Cleaner create() {
		return new Cleaner();
	}

	public Cleanable register(Object o, Runnable r) {
		return new Cleanable() {
			private boolean done;

			@Override
			public void clean() {
				if (!this.done) {
					this.done = true;
					r.run();
				}
			}
		};
	}

	public interface Cleanable {
		void clean();
	}
}
