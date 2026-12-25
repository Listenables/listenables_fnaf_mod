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
    private WorldSettings() {}

    public enum Option {
        ROAM("roaming", true, 1),
        AMBIENT("ambient", true, 2),
        NOTICE("notice", true, 4),
        NIGHT_TRUCK("night_truck", false, 8),
        DEBUG("debug", false, 16);

        public final GameRule<Boolean> rule;
        private final int oldMask;

        Option(String name, boolean defaultValue, int oldMask) {
            this.oldMask = oldMask;
            rule = GameRuleBuilder.forBoolean(defaultValue).category(GameRuleCategory.MISC)
                    .buildAndRegister(ListenableSFiveNightsAtFreddyS.id(name));
        }

        public boolean enabled(Level level) {
            return ((ServerLevel) level).getGameRules().get(rule);
        }
    }

    public static void initialize() {
        Option[] options = Option.values();
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            var world = server.overworld();
            LegacySettings saved = world.getDataStorage().get(LegacySettings.TYPE);
            if (saved == null || saved.flags < 0) return;
            for (Option option : options) {
                world.getGameRules().set(option.rule, (saved.flags & option.oldMask) != 0, server);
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
        return time >= 13000 && time < 23000;
    }

    public static boolean allowTruck(Level level) {
        return !night(level) || Option.NIGHT_TRUCK.enabled(level);
    }
}
