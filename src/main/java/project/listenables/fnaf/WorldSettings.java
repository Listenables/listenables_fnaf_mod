package project.listenables.fnaf;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class WorldSettings {
    static final ModDefaults DEFAULTS = new ModDefaults(net.fabricmc.loader.api.FabricLoader.getInstance()
            .getConfigDir().resolve("listenables_fnaf.properties"));

    private WorldSettings() {}

    public enum Option {
        ROAM("roaming", true, 1,
                "Let animatronics leave their stages and roam during the configured night."),
        AMBIENT("ambient", true, 2,
                "Play ambient animatronic sounds at night."),
        NOTICE("notice", true, 4,
                "Play a sound when a roaming animatronic detects a player within notice_distance."),
        NIGHT_TRUCK("night_truck", false, 8,
                "Allow players to use the hand truck at night."),
        DEBUG("debug", false, 16,
                "Log animatronic state changes for troubleshooting."),
        JOIN_MESSAGE("join_message", true, 0,
                "Welcome each player once per world. Players can always replay it with /lfnaf welcome."),
        JUMPSCARES("jumpscares", true, 0,
                "Play jumpscares on lethal animatronic hits and enable Freddy's blackout events. Turning this off does not prevent normal damage."),
        DECORATION_ROTATION("decoration_rotation", true, 0,
                "Allow players to rotate supported decorations by sneak-clicking."),
        RANDOM_WALL_DECOR("random_wall_decor", true, 0,
                "Choose a random design when placing wall decorations."),
        TAKE_FOOD("take_food", true, 0,
                "Let players retrieve displayed food from plates and pizza stands."),
        DOORS_REQUIRE_POWER("doors_require_power", true, 0,
                "Keep unpowered security doors open until they receive power."),
        LIGHTS_REQUIRE_POWER("lights_require_power", true, 0,
                "Require a powered breaker connection for lights to turn on."),
        BREAKER_FLICKER("breaker_flicker", true, 0,
                "Flicker connected lights when the breaker reaches its warning threshold."),
        BREAKER_BUZZ("breaker_buzz", true, 0,
                "Sound a warning at the breaker when its load reaches the warning threshold."),
        BREAKER_SYNC("breaker_sync", true, 0,
                "Use the power-off sound duration for the reset cooldown. Turn off to use breaker_cooldown."),
        BREAKER_AUTO_RESTORE("breaker_auto_restore", true, 0,
                "Automatically reset tripped breakers during the day."),
        BREAKER_RESTORE_SYNC("breaker_restore_sync", true, 0,
                "Wait for the power-on sound to finish before restoring power. Turn off to use breaker_restore."),
        BLACKOUT_LINKED("blackout_linked", true, 0,
                "Require Freddy to be linked to the affected breaker for a blackout event."),
        BLACKOUT_TELEPORT("blackout_teleport", true, 0,
                "Allow Freddy to teleport closer if he cannot reach the player in Classic mode."),
        FLASH_EYES("flash_eyes", true, 0,
                "Flash Freddy's eyes during the music box sequence."),
        CANCEL_ON_RESTORE("cancel_on_restore", true, 0,
                "End Freddy's blackout event early when power returns."),
        ALLOW_MOVEMENT("allow_movement", true, 0,
                "Let the player move during the music box and the silence that follows."),
        BLACKOUT_THREATS("blackout_threats", false, 0,
                "Let other animatronics threaten the player during a blackout when movement is allowed."),
        BLACKOUT_LETHAL("blackout_lethal", true, 0,
                "Allow Freddy's blackout jumpscare to kill the player."),
        BLACKOUT_REPEAT("blackout_repeat", false, 0,
                "Let Freddy trigger more than one event during the same outage.");

        public final String description;
        public final GameRule<Boolean> rule;
        private final int oldMask;

        Option(String name, boolean defaultValue, int oldMask, String description) {
            this.description = description;
            this.oldMask = oldMask;
            rule = GameRuleBuilder.forBoolean(DEFAULTS.bool(name, defaultValue)).category(GameRuleCategory.MISC)
                    .buildAndRegister(ListenableSFiveNightsAtFreddyS.id(name));
        }

        public boolean enabled(Level level) {
            return ((ServerLevel) level).getGameRules().get(rule);
        }
    }

    public enum NumberRule {
        AMBIENT_FREQUENCY("ambient_frequency", 1, 0, 2,
                "Choose how often nighttime ambient sounds play."),
        NOTICE_DISTANCE("notice_distance", 10, 1, 64,
                "Set how close an alerted animatronic must get before its detection sound plays."),
        ROAM_START("roam_start", 13000, 0, 23999,
                "Set when night begins for roaming, power usage and blackout events."),
        ROAM_END("roam_end", 23000, 0, 23999,
                "Set when night ends. The night window can cross midnight."),
        STAGE_TIMEOUT("stage_timeout", 45, 5, 120,
                "Set how long an animatronic can spend returning to its stage before teleporting back."),
        FOXY_COOLDOWN("foxy_cooldown", 12, 5, 60,
                "Set the interval between Foxy's running sounds during a chase."),
        DETECTION_DISTANCE("detection_distance", 24, 1, 64,
                "Set how far animatronics can detect players. Sound distance is separate."),
        BREAKER_DAY("breaker_day", 2, 0, 30,
                "Scale daytime power use. A value of 2 draws 20% of normal load."),
        BREAKER_NIGHT("breaker_night", 15, 0, 30,
                "Scale nighttime power use. A value of 15 draws 150% of normal load."),
        BREAKER_LIMIT("breaker_limit", 8, 1, 64,
                "Set the maximum load a normal breaker can supply. Device costs and time multipliers affect the total."),
        BREAKER_WARNING("breaker_warning", 80, 0, 100,
                "Warn nearby players at this percentage of breaker capacity."),
        BREAKER_GRACE("breaker_grace", 3, 0, 30,
                "Set how long a breaker can stay overloaded before it trips."),
        BREAKER_COOLDOWN("breaker_cooldown", 19, 0, 120,
                "Set the wait before a breaker can be reset when breaker_sync is off."),
        BREAKER_RESTORE("breaker_restore", 2, 0, 30,
                "Set the startup delay before devices regain power when breaker_restore_sync is off."),
        BREAKER_RELAY("breaker_relay", 8, 0, 32,
                "Play power sounds for distant players within this distance of a connected device."),
        EMERGENCY_CAPACITY("emergency_capacity", 25, 0, 100,
                "Reserve this percentage of breaker capacity for emergency devices during an outage."),
        CONNECTOR_RANGE("connector_range", 64, 1, 64,
                "Limit how far a connector can link devices."),
        LIGHT_COOLDOWN("light_cooldown", 20, 0, 120,
                "Set how long the light button stays locked after its light times out."),
        DOOR_OPEN_COST("door_open_cost", 1, 0, 16,
                "Set the load of each open security door before time multipliers."),
        DOOR_CLOSED_COST("door_closed_cost", 6, 0, 16,
                "Set the load of each closed security door before time multipliers."),
        BLACKOUT_MODE("blackout_mode", 2, 0, 4,
                "Classic lets Freddy approach or teleport. Balanced allows time to restore power. Encounter starts on a lethal Freddy hit during an outage. Atmospheric skips the final jumpscare."),
        BLACKOUT_TIME("blackout_time", 0, 0, 2,
                "Choose when Freddy's blackout events can start."),
        BLACKOUT_TRIGGER("blackout_trigger", 0, 0, 1,
                "Choose whether switching a breaker off manually can also trigger Freddy."),
        MUSIC_DELAY_MIN("music_delay_min", 1, 0, 60,
                "Set the shortest wait before the music box starts."),
        MUSIC_DELAY_MAX("music_delay_max", 10, 0, 60,
                "Set the longest wait before the music box starts."),
        MUSIC_MIN("music_min", 15, 1, 61,
                "Set the shortest music box duration. Balanced mode may extend it for power restoration."),
        MUSIC_MAX("music_max", 61, 1, 61,
                "Set the longest randomized music duration before any Balanced mode extension."),
        SILENCE_MIN("silence_min", 1, 0, 15,
                "Set the shortest silence after the music stops."),
        SILENCE_MAX("silence_max", 5, 0, 15,
                "Set the longest silence after the music stops."),
        WARP_MIN("warp_min", 5, 2, 20,
                "Set the minimum teleport distance from the player in Classic mode."),
        WARP_MAX("warp_max", 10, 2, 20,
                "Set the maximum teleport distance from the player in Classic mode."),
        BLACKOUT_RANGE("blackout_range", 32, 4, 64,
                "Set the range for finding a player for Freddy's blackout event.");

        public final String description;
        public final GameRule<Integer> rule;
        NumberRule(String id, int value, int min, int max, String description) {
            this.description = description;
            rule = GameRuleBuilder.forInteger(DEFAULTS.number(id, value, min, max)).range(min, max).category(GameRuleCategory.MISC)
                    .buildAndRegister(ListenableSFiveNightsAtFreddyS.id(id));
        }
        public int get(Level level) {
            return ((ServerLevel) level).getGameRules().get(rule);
        }
    }

    public static void initialize() {
        Option[] options = Option.values();
        NumberRule.values();
        DEFAULTS.finish();
        net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var player = handler.getPlayer();
            if (Option.JOIN_MESSAGE.enabled(player.level())) Welcome.show(player, false);
        });
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            var world = server.overworld();
            LegacySettings saved = world.getDataStorage().get(LegacySettings.TYPE);
            if (saved == null || saved.flags < 0) return;
            for (Option option : options) {
                if (option.oldMask != 0) world.getGameRules().set(option.rule, (saved.flags & option.oldMask) != 0, server);
            }
            saved.flags = -1;
            saved.setDirty();
        });
    }

    // Only read the former Configurationator data once. New worlds use native rules exclusively.
    private static final class LegacySettings extends SavedData {
        static final SavedDataType<LegacySettings> TYPE = new SavedDataType<>(
                ListenableSFiveNightsAtFreddyS.id("settings"), () -> new LegacySettings(-1),
                Codec.INT.xmap(LegacySettings::new, value -> value.flags), null);
        private int flags;
        LegacySettings(int flags) { this.flags = flags; }
    }

    public static boolean night(Level level) {
        long time = Math.floorMod(level.getOverworldClockTime(), 24000L);
        if (level.isClientSide()) return time >= 13000 && time < 23000;
        int start = NumberRule.ROAM_START.get(level), end = NumberRule.ROAM_END.get(level);
        return start <= end ? time >= start && time < end : time >= start || time < end;
    }

    public static boolean allowTruck(Level level) {
        return !night(level) || Option.NIGHT_TRUCK.enabled(level);
    }
}
