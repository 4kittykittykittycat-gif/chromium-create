package net.minecraftforge.server;

import chromiummod.ModPack;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.ForgeI18n;

/** English texts of the game and the mods for the time before the resource packs are read, and for the world. */
public class LanguageHook {
	private static final Pattern NUMBERS = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
	private static final List<Map<String, String>> TABLES = new ArrayList<>(2);
	private static Map<String, String> texts;

	public static void captureLanguageMap(Map<String, String> table) {
		TABLES.add(table);
		if (texts != null) {
			table.putAll(texts);
		}
	}

	/** "%2$d" and "%.1f" become "%2$s" and "%s". By hand: TeaVM's replaceAll stops at a group that isn't there. */
	private static String plain(String text) {
		if (text.indexOf('%') < 0) {
			return text;
		}
		Matcher m = NUMBERS.matcher(text);
		StringBuilder b = new StringBuilder();
		int at = 0;
		while (m.find()) {
			b.append(text, at, m.start()).append('%').append(m.group(1) == null ? "" : m.group(1)).append('s');
			at = m.end();
		}
		return b.append(text, at, text.length()).toString();
	}

	private static void load(String... files) {
		texts = new HashMap<>(9000);
		for (String f : files) {
			byte[] b = ModPack.raw(f);
			if (b != null) {
				JsonParser.parseString(new String(b, StandardCharsets.UTF_8)).getAsJsonObject().entrySet()
						.forEach(e -> texts.put(e.getKey(), plain(e.getValue().getAsString())));
			}
		}
		TABLES.forEach(t -> t.putAll(texts));
		ForgeI18n.loadLanguageData(texts);
	}

	public static void loadForgeAndMCLangs() {
		load("assets/minecraft/lang/en_us.json", "mod-forge/assets/forge/lang/en_us.json");
	}

	static void loadLanguagesOnServer(MinecraftServer server) {
		load("assets/minecraft/lang/en_us.json", "mod-forge/assets/forge/lang/en_us.json", "mod-ponder/assets/ponder/lang/en_us.json", "mod-create/assets/create/lang/en_us.json");
	}
}
