package net.minecraftforge.fml;

import java.util.Map;
import net.minecraftforge.forgespi.language.IModInfo;
import org.apache.maven.artifact.versioning.ComparableVersion;

/** Mods here are part of the page, so there is nothing to look for. */
public class VersionChecker {
	private static final CheckResult NONE = new CheckResult(Status.UP_TO_DATE, null, Map.of(), null);

	public static void startVersionCheck() {
	}

	public static CheckResult getResult(IModInfo mod) {
		return NONE;
	}

	public enum Status {
		PENDING, FAILED, UP_TO_DATE, OUTDATED(3, true), AHEAD, BETA, BETA_OUTDATED(6, true);

		final int sheetOffset;
		final boolean draw;
		final boolean animated;

		Status() {
			this(0, false);
		}

		Status(int offset, boolean draw) {
			this.sheetOffset = offset;
			this.draw = draw;
			this.animated = draw;
		}

		public int getSheetOffset() {
			return this.sheetOffset;
		}

		public boolean shouldDraw() {
			return this.draw;
		}

		public boolean isAnimated() {
			return this.animated;
		}

		public boolean isOutdated() {
			return this == OUTDATED || this == BETA_OUTDATED;
		}
	}

	public record CheckResult(Status status, ComparableVersion target, Map<ComparableVersion, String> changes, String url) {
	}
}
