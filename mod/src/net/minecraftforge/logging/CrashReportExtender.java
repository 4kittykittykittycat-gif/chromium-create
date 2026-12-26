package net.minecraftforge.logging;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import net.minecraft.CrashReport;
import net.minecraft.SystemReport;
import net.minecraftforge.fml.CrashReportCallables;
import net.minecraftforge.fml.ISystemReportExtender;
import net.minecraftforge.fml.LoadingFailedException;
import net.minecraftforge.fml.ModList;
import org.apache.logging.log4j.Logger;

/** What Forge adds to a crash report, without the parts that look into jars. */
public class CrashReportExtender {
	public static void extendSystemReport(SystemReport r) {
		for (ISystemReportExtender e : CrashReportCallables.allCrashCallables()) {
			if (e.isActive()) {
				r.setDetail(e.getLabel(), e);
			}
		}
		r.setDetail("Mods", () -> String.join(", ", ModList.get().getMods().stream().map(m -> m.getModId() + " " + m.getVersion()).toList()));
	}

	public static void addCrashReportHeader(StringBuilder b, CrashReport r) {
	}

	public static String generateEnhancedStackTrace(Throwable t) {
		StringWriter w = new StringWriter();
		t.printStackTrace(new PrintWriter(w, true));
		return w.toString();
	}

	public static String generateEnhancedStackTrace(StackTraceElement[] trace) {
		StringBuilder b = new StringBuilder();
		for (StackTraceElement e : trace) {
			b.append("\n\tat ").append(e);
		}
		return b.toString();
	}

	public static File dumpModLoadingCrashReport(Logger logger, LoadingFailedException e, File folder) {
		e.getErrors().forEach(x -> logger.fatal("A mod could not be loaded", x.getCause() == null ? x : x.getCause()));
		return null;
	}
}
