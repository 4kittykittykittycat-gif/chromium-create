package org.apache.logging.log4j;

import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.message.MessageFactory;
import org.apache.logging.log4j.util.MessageSupplier;
import org.apache.logging.log4j.util.Supplier;

/** The browser build has no log4j: the mods' messages go where the game's own go. Debug and trace are left out. */
public interface Logger {
	void log(Level level, String text, Object... args);

	default MessageFactory getMessageFactory() {
		return (text, args) -> () -> org.slf4j.helpers.MessageFormatter.arrayFormat(text, args).getMessage();
	}

	default boolean isDebugEnabled(Marker m) {
		return false;
	}

	default boolean isEnabled(Level level, Marker m) {
		return level.ordinal() <= Level.INFO.ordinal();
	}

	default void catching(Level level, Throwable t) {
		this.log(level, "Caught", t);
	}

	default void fatal(String s) {
		this.log(Level.FATAL, s);
	}

	default void fatal(String s, Throwable t) {
		this.log(Level.FATAL, s, t);
	}

	default void fatal(String s, Object a) {
		this.log(Level.FATAL, s, a);
	}

	default void fatal(String s, Object a, Object b) {
		this.log(Level.FATAL, s, a, b);
	}

	default void fatal(String s, Object a, Object b, Object c) {
		this.log(Level.FATAL, s, a, b, c);
	}

	default void fatal(String s, Object a, Object b, Object c, Object d) {
		this.log(Level.FATAL, s, a, b, c, d);
	}

	default void fatal(String s, Object a, Object b, Object c, Object d, Object e) {
		this.log(Level.FATAL, s, a, b, c, d, e);
	}

	default void fatal(String s, Object a, Object b, Object c, Object d, Object e, Object f) {
		this.log(Level.FATAL, s, a, b, c, d, e, f);
	}

	default void fatal(String s, Object... a) {
		this.log(Level.FATAL, s, a);
	}

	default void fatal(String s, Supplier<?>... a) {
		Object[] v = new Object[a.length];
		for (int i = 0; i < v.length; i++) {
			v[i] = a[i].get();
		}
		this.log(Level.FATAL, s, v);
	}

	default void fatal(MessageSupplier s) {
		this.log(Level.FATAL, s.get().getFormattedMessage());
	}

	default void fatal(Message s) {
		this.log(Level.FATAL, s.getFormattedMessage());
	}

	default void fatal(Object s) {
		this.log(Level.FATAL, String.valueOf(s));
	}

	default void fatal(Marker m, String s) {
		this.log(Level.FATAL, s);
	}

	default void fatal(Marker m, String s, Throwable t) {
		this.log(Level.FATAL, s, t);
	}

	default void fatal(Marker m, String s, Object a) {
		this.log(Level.FATAL, s, a);
	}

	default void fatal(Marker m, String s, Object a, Object b) {
		this.log(Level.FATAL, s, a, b);
	}

	default void fatal(Marker m, String s, Object a, Object b, Object c) {
		this.log(Level.FATAL, s, a, b, c);
	}

	default void fatal(Marker m, String s, Object a, Object b, Object c, Object d) {
		this.log(Level.FATAL, s, a, b, c, d);
	}

	default void fatal(Marker m, String s, Object a, Object b, Object c, Object d, Object e) {
		this.log(Level.FATAL, s, a, b, c, d, e);
	}

	default void fatal(Marker m, String s, Object a, Object b, Object c, Object d, Object e, Object f) {
		this.log(Level.FATAL, s, a, b, c, d, e, f);
	}

	default void fatal(Marker m, String s, Object... a) {
		this.log(Level.FATAL, s, a);
	}

	default void fatal(Marker m, String s, Supplier<?>... a) {
		Object[] v = new Object[a.length];
		for (int i = 0; i < v.length; i++) {
			v[i] = a[i].get();
		}
		this.log(Level.FATAL, s, v);
	}

	default void fatal(Marker m, MessageSupplier s) {
		this.log(Level.FATAL, s.get().getFormattedMessage());
	}

	default void fatal(Marker m, Message s) {
		this.log(Level.FATAL, s.getFormattedMessage());
	}

	default void fatal(Marker m, Object s) {
		this.log(Level.FATAL, String.valueOf(s));
	}

	default void error(String s) {
		this.log(Level.ERROR, s);
	}

	default void error(String s, Throwable t) {
		this.log(Level.ERROR, s, t);
	}

	default void error(String s, Object a) {
		this.log(Level.ERROR, s, a);
	}

	default void error(String s, Object a, Object b) {
		this.log(Level.ERROR, s, a, b);
	}

	default void error(String s, Object a, Object b, Object c) {
		this.log(Level.ERROR, s, a, b, c);
	}

	default void error(String s, Object a, Object b, Object c, Object d) {
		this.log(Level.ERROR, s, a, b, c, d);
	}

	default void error(String s, Object a, Object b, Object c, Object d, Object e) {
		this.log(Level.ERROR, s, a, b, c, d, e);
	}

	default void error(String s, Object a, Object b, Object c, Object d, Object e, Object f) {
		this.log(Level.ERROR, s, a, b, c, d, e, f);
	}

	default void error(String s, Object... a) {
		this.log(Level.ERROR, s, a);
	}

	default void error(String s, Supplier<?>... a) {
		Object[] v = new Object[a.length];
		for (int i = 0; i < v.length; i++) {
			v[i] = a[i].get();
		}
		this.log(Level.ERROR, s, v);
	}

	default void error(MessageSupplier s) {
		this.log(Level.ERROR, s.get().getFormattedMessage());
	}

	default void error(Message s) {
		this.log(Level.ERROR, s.getFormattedMessage());
	}

	default void error(Object s) {
		this.log(Level.ERROR, String.valueOf(s));
	}

	default void error(Marker m, String s) {
		this.log(Level.ERROR, s);
	}

	default void error(Marker m, String s, Throwable t) {
		this.log(Level.ERROR, s, t);
	}

	default void error(Marker m, String s, Object a) {
		this.log(Level.ERROR, s, a);
	}

	default void error(Marker m, String s, Object a, Object b) {
		this.log(Level.ERROR, s, a, b);
	}

	default void error(Marker m, String s, Object a, Object b, Object c) {
		this.log(Level.ERROR, s, a, b, c);
	}

	default void error(Marker m, String s, Object a, Object b, Object c, Object d) {
		this.log(Level.ERROR, s, a, b, c, d);
	}

	default void error(Marker m, String s, Object a, Object b, Object c, Object d, Object e) {
		this.log(Level.ERROR, s, a, b, c, d, e);
	}

	default void error(Marker m, String s, Object a, Object b, Object c, Object d, Object e, Object f) {
		this.log(Level.ERROR, s, a, b, c, d, e, f);
	}

	default void error(Marker m, String s, Object... a) {
		this.log(Level.ERROR, s, a);
	}

	default void error(Marker m, String s, Supplier<?>... a) {
		Object[] v = new Object[a.length];
		for (int i = 0; i < v.length; i++) {
			v[i] = a[i].get();
		}
		this.log(Level.ERROR, s, v);
	}

	default void error(Marker m, MessageSupplier s) {
		this.log(Level.ERROR, s.get().getFormattedMessage());
	}

	default void error(Marker m, Message s) {
		this.log(Level.ERROR, s.getFormattedMessage());
	}

	default void error(Marker m, Object s) {
		this.log(Level.ERROR, String.valueOf(s));
	}

	default void warn(String s) {
		this.log(Level.WARN, s);
	}

	default void warn(String s, Throwable t) {
		this.log(Level.WARN, s, t);
	}

	default void warn(String s, Object a) {
		this.log(Level.WARN, s, a);
	}

	default void warn(String s, Object a, Object b) {
		this.log(Level.WARN, s, a, b);
	}

	default void warn(String s, Object a, Object b, Object c) {
		this.log(Level.WARN, s, a, b, c);
	}

	default void warn(String s, Object a, Object b, Object c, Object d) {
		this.log(Level.WARN, s, a, b, c, d);
	}

	default void warn(String s, Object a, Object b, Object c, Object d, Object e) {
		this.log(Level.WARN, s, a, b, c, d, e);
	}

	default void warn(String s, Object a, Object b, Object c, Object d, Object e, Object f) {
		this.log(Level.WARN, s, a, b, c, d, e, f);
	}

	default void warn(String s, Object... a) {
		this.log(Level.WARN, s, a);
	}

	default void warn(String s, Supplier<?>... a) {
		Object[] v = new Object[a.length];
		for (int i = 0; i < v.length; i++) {
			v[i] = a[i].get();
		}
		this.log(Level.WARN, s, v);
	}

	default void warn(MessageSupplier s) {
		this.log(Level.WARN, s.get().getFormattedMessage());
	}

	default void warn(Message s) {
		this.log(Level.WARN, s.getFormattedMessage());
	}

	default void warn(Object s) {
		this.log(Level.WARN, String.valueOf(s));
	}

	default void warn(Marker m, String s) {
		this.log(Level.WARN, s);
	}

	default void warn(Marker m, String s, Throwable t) {
		this.log(Level.WARN, s, t);
	}

	default void warn(Marker m, String s, Object a) {
		this.log(Level.WARN, s, a);
	}

	default void warn(Marker m, String s, Object a, Object b) {
		this.log(Level.WARN, s, a, b);
	}

	default void warn(Marker m, String s, Object a, Object b, Object c) {
		this.log(Level.WARN, s, a, b, c);
	}

	default void warn(Marker m, String s, Object a, Object b, Object c, Object d) {
		this.log(Level.WARN, s, a, b, c, d);
	}

	default void warn(Marker m, String s, Object a, Object b, Object c, Object d, Object e) {
		this.log(Level.WARN, s, a, b, c, d, e);
	}

	default void warn(Marker m, String s, Object a, Object b, Object c, Object d, Object e, Object f) {
		this.log(Level.WARN, s, a, b, c, d, e, f);
	}

	default void warn(Marker m, String s, Object... a) {
		this.log(Level.WARN, s, a);
	}

	default void warn(Marker m, String s, Supplier<?>... a) {
		Object[] v = new Object[a.length];
		for (int i = 0; i < v.length; i++) {
			v[i] = a[i].get();
		}
		this.log(Level.WARN, s, v);
	}

	default void warn(Marker m, MessageSupplier s) {
		this.log(Level.WARN, s.get().getFormattedMessage());
	}

	default void warn(Marker m, Message s) {
		this.log(Level.WARN, s.getFormattedMessage());
	}

	default void warn(Marker m, Object s) {
		this.log(Level.WARN, String.valueOf(s));
	}

	default void info(String s) {
		this.log(Level.INFO, s);
	}

	default void info(String s, Throwable t) {
		this.log(Level.INFO, s, t);
	}

	default void info(String s, Object a) {
		this.log(Level.INFO, s, a);
	}

	default void info(String s, Object a, Object b) {
		this.log(Level.INFO, s, a, b);
	}

	default void info(String s, Object a, Object b, Object c) {
		this.log(Level.INFO, s, a, b, c);
	}

	default void info(String s, Object a, Object b, Object c, Object d) {
		this.log(Level.INFO, s, a, b, c, d);
	}

	default void info(String s, Object a, Object b, Object c, Object d, Object e) {
		this.log(Level.INFO, s, a, b, c, d, e);
	}

	default void info(String s, Object a, Object b, Object c, Object d, Object e, Object f) {
		this.log(Level.INFO, s, a, b, c, d, e, f);
	}

	default void info(String s, Object... a) {
		this.log(Level.INFO, s, a);
	}

	default void info(String s, Supplier<?>... a) {
		Object[] v = new Object[a.length];
		for (int i = 0; i < v.length; i++) {
			v[i] = a[i].get();
		}
		this.log(Level.INFO, s, v);
	}

	default void info(MessageSupplier s) {
		this.log(Level.INFO, s.get().getFormattedMessage());
	}

	default void info(Message s) {
		this.log(Level.INFO, s.getFormattedMessage());
	}

	default void info(Object s) {
		this.log(Level.INFO, String.valueOf(s));
	}

	default void info(Marker m, String s) {
		this.log(Level.INFO, s);
	}

	default void info(Marker m, String s, Throwable t) {
		this.log(Level.INFO, s, t);
	}

	default void info(Marker m, String s, Object a) {
		this.log(Level.INFO, s, a);
	}

	default void info(Marker m, String s, Object a, Object b) {
		this.log(Level.INFO, s, a, b);
	}

	default void info(Marker m, String s, Object a, Object b, Object c) {
		this.log(Level.INFO, s, a, b, c);
	}

	default void info(Marker m, String s, Object a, Object b, Object c, Object d) {
		this.log(Level.INFO, s, a, b, c, d);
	}

	default void info(Marker m, String s, Object a, Object b, Object c, Object d, Object e) {
		this.log(Level.INFO, s, a, b, c, d, e);
	}

	default void info(Marker m, String s, Object a, Object b, Object c, Object d, Object e, Object f) {
		this.log(Level.INFO, s, a, b, c, d, e, f);
	}

	default void info(Marker m, String s, Object... a) {
		this.log(Level.INFO, s, a);
	}

	default void info(Marker m, String s, Supplier<?>... a) {
		Object[] v = new Object[a.length];
		for (int i = 0; i < v.length; i++) {
			v[i] = a[i].get();
		}
		this.log(Level.INFO, s, v);
	}

	default void info(Marker m, MessageSupplier s) {
		this.log(Level.INFO, s.get().getFormattedMessage());
	}

	default void info(Marker m, Message s) {
		this.log(Level.INFO, s.getFormattedMessage());
	}

	default void info(Marker m, Object s) {
		this.log(Level.INFO, String.valueOf(s));
	}

	default void debug(String s) {
	}

	default void debug(String s, Throwable t) {
	}

	default void debug(String s, Object a) {
	}

	default void debug(String s, Object a, Object b) {
	}

	default void debug(String s, Object a, Object b, Object c) {
	}

	default void debug(String s, Object a, Object b, Object c, Object d) {
	}

	default void debug(String s, Object a, Object b, Object c, Object d, Object e) {
	}

	default void debug(String s, Object a, Object b, Object c, Object d, Object e, Object f) {
	}

	default void debug(String s, Object... a) {
	}

	default void debug(String s, Supplier<?>... a) {
	}

	default void debug(MessageSupplier s) {
	}

	default void debug(Message s) {
	}

	default void debug(Object s) {
	}

	default void debug(Marker m, String s) {
	}

	default void debug(Marker m, String s, Throwable t) {
	}

	default void debug(Marker m, String s, Object a) {
	}

	default void debug(Marker m, String s, Object a, Object b) {
	}

	default void debug(Marker m, String s, Object a, Object b, Object c) {
	}

	default void debug(Marker m, String s, Object a, Object b, Object c, Object d) {
	}

	default void debug(Marker m, String s, Object a, Object b, Object c, Object d, Object e) {
	}

	default void debug(Marker m, String s, Object a, Object b, Object c, Object d, Object e, Object f) {
	}

	default void debug(Marker m, String s, Object... a) {
	}

	default void debug(Marker m, String s, Supplier<?>... a) {
	}

	default void debug(Marker m, MessageSupplier s) {
	}

	default void debug(Marker m, Message s) {
	}

	default void debug(Marker m, Object s) {
	}

	default void trace(String s) {
	}

	default void trace(String s, Throwable t) {
	}

	default void trace(String s, Object a) {
	}

	default void trace(String s, Object a, Object b) {
	}

	default void trace(String s, Object a, Object b, Object c) {
	}

	default void trace(String s, Object a, Object b, Object c, Object d) {
	}

	default void trace(String s, Object a, Object b, Object c, Object d, Object e) {
	}

	default void trace(String s, Object a, Object b, Object c, Object d, Object e, Object f) {
	}

	default void trace(String s, Object... a) {
	}

	default void trace(String s, Supplier<?>... a) {
	}

	default void trace(MessageSupplier s) {
	}

	default void trace(Message s) {
	}

	default void trace(Object s) {
	}

	default void trace(Marker m, String s) {
	}

	default void trace(Marker m, String s, Throwable t) {
	}

	default void trace(Marker m, String s, Object a) {
	}

	default void trace(Marker m, String s, Object a, Object b) {
	}

	default void trace(Marker m, String s, Object a, Object b, Object c) {
	}

	default void trace(Marker m, String s, Object a, Object b, Object c, Object d) {
	}

	default void trace(Marker m, String s, Object a, Object b, Object c, Object d, Object e) {
	}

	default void trace(Marker m, String s, Object a, Object b, Object c, Object d, Object e, Object f) {
	}

	default void trace(Marker m, String s, Object... a) {
	}

	default void trace(Marker m, String s, Supplier<?>... a) {
	}

	default void trace(Marker m, MessageSupplier s) {
	}

	default void trace(Marker m, Message s) {
	}

	default void trace(Marker m, Object s) {
	}

	final class Page implements Logger {
		private final org.slf4j.Logger out;

		Page(String name) {
			this.out = org.slf4j.LoggerFactory.getLogger(name);
		}

		@Override
		public void log(Level level, String text, Object... args) {
			switch (level) {
				case FATAL, ERROR -> this.out.error(text, args);
				case WARN -> this.out.warn(text, args);
				case INFO -> this.out.info(text, args);
				default -> {
				}
			}
		}
	}
}
