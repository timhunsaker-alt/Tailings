package dev.wildcatter.tailings.client;

import dev.wildcatter.tailings.RuleFile;
import dev.wildcatter.tailings.Tailings;
import dev.wildcatter.tailings.platform.Platform;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * The player's own client settings, {@code config/tailings-client.properties}: written with its defaults the first time the game starts,
 * read once. Visual only; nothing here reaches a server or a world.
 */
public final class ClientSettings {
	private static final String FILE = "tailings-client.properties";
	private static final String DEFAULTS = """
			# Tailings client settings: how the machines look and feel to you. Nothing here changes a world.
			# A subtle shake of your view near a running gyratory crusher (true or false).
			cameraShake=true
			""";
	private static Boolean cameraShake;

	private ClientSettings() {
	}

	/** Whether a running gyratory shakes the view of a player close by. */
	public static boolean cameraShake() {
		if (cameraShake == null) {
			load();
		}
		return cameraShake;
	}

	private static void load() {
		cameraShake = true;
		try {
			Path file = Platform.INSTANCE.configDir().resolve(FILE);
			if (!Files.exists(file)) {
				Files.createDirectories(file.getParent());
				Files.writeString(file, DEFAULTS);
				return;
			}
			List<String> lines = Files.readAllLines(file);
			Boolean shake = RuleFile.value(lines, "cameraShake");
			cameraShake = shake == null || shake;
		} catch (IOException | RuntimeException e) {
			Tailings.LOGGER.warn("Could not read config/{}, using its defaults: {}", FILE, e.toString());
		}
	}
}
