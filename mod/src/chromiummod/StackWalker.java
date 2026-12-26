package chromiummod;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

/** java.lang.StackWalker, which browsers don't have. "Who called me" checks get their answer at build time (mod/Weave.java). */
public final class StackWalker {
	public enum Option {
		RETAIN_CLASS_REFERENCE
	}

	public static StackWalker getInstance() {
		return new StackWalker();
	}

	public static StackWalker getInstance(Option o) {
		return new StackWalker();
	}

	public void forEach(Consumer<?> c) {
	}

	public <T> T walk(Function<Stream<Object>, T> f) {
		return f.apply(Stream.empty());
	}
}
