package project.listenables.fnaf;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

import static project.listenables.fnaf.ListenableSFiveNightsAtFreddyS.LOGGER;

/** Startup presets for native gamerule registration. Never writes into world saves. */
final class ModDefaults {
    record Help(String section, String values) {}
    private final Map<String, Help> help = new LinkedHashMap<>();

    Help help(String key) {
        return help.get(key);
    }

    private final Path file;
    private final Properties values = new Properties();
    private final Map<String, StringBuilder> sections = new LinkedHashMap<>();

    ModDefaults(Path file) {
        this.file = file;
        if (Files.notExists(file)) return;
        try (var reader = Files.newBufferedReader(file)) {
            values.load(reader);
        } catch (IOException | IllegalArgumentException error) {
            values.clear();
            LOGGER.warn("Cannot read {}. Using built-in defaults.", file, error);
        }
    }

    boolean bool(String key, boolean fallback) {
        String value = read(key, fallback, "true or false");
        if ("true".equalsIgnoreCase(value)) return true;
        if ("false".equalsIgnoreCase(value)) return false;
        if (value != null) invalid(key, value, fallback);
        return fallback;
    }

    int number(String key, int fallback, int min, int max) {
        String value = read(key, fallback, min + " to " + max);
        if (value == null) return fallback;
        try {
            int parsed = Integer.parseInt(value);
            if (parsed >= min && parsed <= max) return parsed;
        } catch (NumberFormatException ignored) {
            // Report malformed and out-of-range values the same way.
        }
        invalid(key, value, fallback);
        return fallback;
    }

    private void invalid(String key, String value, Object fallback) {
        LOGGER.warn("Invalid {}={} in {}. Using {}.", key, value, file, fallback);
    }

    private String read(String key, Object fallback, String range) {
        String section = switch (key) {
            case "join_message", "debug" -> "General";
            case "decoration_rotation", "random_wall_decor", "take_food" -> "Decorations";
            case "roaming", "night_truck", "jumpscares", "ambient", "notice", "ambient_frequency",
                    "notice_distance", "roam_start", "roam_end", "stage_timeout", "foxy_cooldown",
                    "detection_distance" -> "Animatronics";
            case "lights_require_power", "doors_require_power", "emergency_capacity", "connector_range",
                    "light_cooldown", "door_open_cost", "door_closed_cost" -> "Power";
            default -> key.startsWith("breaker_") ? "Power" : "Freddy blackout";
        };
        String hint = switch (key) {
            case "blackout_mode" -> "0 disabled, 1 classic, 2 balanced, 3 encounter, 4 atmospheric";
            case "blackout_time" -> "0 night, 1 any time, 2 day";
            case "blackout_trigger" -> "0 trips only, 1 include manual shutdowns";
            case "ambient_frequency" -> "0 low, 1 normal, 2 high";
            case "breaker_day", "breaker_night" -> "tenths of normal load (10 = 1x)";
            case "door_open_cost", "door_closed_cost" -> "quarters of a device (4 = 1 device)";
            case "breaker_sync" -> "use shutdown sound length instead of breaker_cooldown";
            case "breaker_restore_sync" -> "use startup sound length instead of breaker_restore";
            case "breaker_warning", "emergency_capacity" -> "percent";
            case "roam_start", "roam_end" -> "Minecraft time of day in ticks";
            case "notice_distance", "detection_distance", "connector_range", "blackout_range",
                    "breaker_relay", "warp_min", "warp_max" -> "blocks";
            case "stage_timeout", "foxy_cooldown", "breaker_grace", "breaker_cooldown", "breaker_restore",
                    "light_cooldown", "music_delay_min", "music_delay_max", "music_min", "music_max",
                    "silence_min", "silence_max" -> "seconds";
            default -> "";
        };
        help.put(key, new Help(section, range + (hint.isEmpty() ? "" : ", " + hint)));
        var text = sections.computeIfAbsent(section, k -> new StringBuilder());
        if (fallback instanceof Integer || !hint.isEmpty())
            text.append("# ").append(range).append(hint.isEmpty() ? "" : ", " + hint).append('\n');
        text.append(key).append('=').append(fallback).append('\n');
        String value = (String) values.remove(key);
        return value == null ? null : value.strip();
    }

    void finish() {
        for (String unknown : values.stringPropertyNames()) LOGGER.warn("Unknown setting {} in {}", unknown, file);
        if (Files.exists(file)) return;
        var text = new StringBuilder("""
                # Listenable's Five Nights at Freddy's
                # Ship this file in config/ on the client for singleplayer and on the server for multiplayer.
                # Restart after editing. Saved world gamerules take precedence over these defaults.
                # Missing keys use built-in defaults. Use true or false for switches.
                """);
        sections.forEach((name, entries) -> text.append("\n# ").append(name).append('\n').append(entries));
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, text, StandardOpenOption.CREATE_NEW);
        } catch (IOException error) {
            LOGGER.warn("Could not create {}. Continuing with built-in defaults.", file, error);
        }
    }
}
