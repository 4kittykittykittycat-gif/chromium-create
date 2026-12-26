package net.minecraftforge.fml;

import java.util.concurrent.Executor;

/** Everything runs right away on the thread that asks. */
public class ModWorkManager {
	private static final DrivenExecutor DIRECT = new DrivenExecutor() {
		@Override
		public boolean selfDriven() {
			return false;
		}

		@Override
		public boolean driveOne() {
			return false;
		}

		@Override
		public void execute(Runnable r) {
			r.run();
		}
	};

	public static DrivenExecutor syncExecutor() {
		return DIRECT;
	}

	public static DrivenExecutor wrappedExecutor(Executor e) {
		return DIRECT;
	}

	public static Executor parallelExecutor() {
		return DIRECT;
	}

	public interface DrivenExecutor extends Executor {
		boolean selfDriven();

		boolean driveOne();

		default void drive(Runnable tick) {
		}
	}
}
