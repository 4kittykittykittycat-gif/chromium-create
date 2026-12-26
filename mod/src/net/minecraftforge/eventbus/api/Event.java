package net.minecraftforge.eventbus.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.minecraftforge.eventbus.ListenerList;

/** Forge already wrote isCancelable, hasResult and getListenerList into every event class (mod/dump). */
public class Event {
	private boolean canceled;
	private Result result = Result.DEFAULT;
	private EventPriority phase;

	public boolean isCancelable() {
		return false;
	}

	public boolean isCanceled() {
		return this.canceled;
	}

	public void setCanceled(boolean cancel) {
		if (!this.isCancelable()) {
			throw new UnsupportedOperationException("Not a cancelable event: " + this.getClass().getName());
		}
		this.canceled = cancel;
	}

	public boolean hasResult() {
		return false;
	}

	public Result getResult() {
		return this.result;
	}

	public void setResult(Result value) {
		this.result = value;
	}

	public ListenerList getListenerList() {
		return EventListenerHelper.getListenerList(this.getClass());
	}

	public EventPriority getPhase() {
		return this.phase;
	}

	public void setPhase(EventPriority value) {
		if (this.phase != null && this.phase.ordinal() >= value.ordinal()) {
			throw new IllegalArgumentException("Attempted to set event phase to " + value + " when already " + this.phase);
		}
		this.phase = value;
	}

	@Retention(RetentionPolicy.RUNTIME)
	@Target({ElementType.TYPE})
	public @interface HasResult {
	}

	public static enum Result {
		DENY, DEFAULT, ALLOW;
	}
}
