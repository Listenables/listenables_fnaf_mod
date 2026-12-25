package project.listenables.fnaf.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

// Minecraft coalesces scheduled ticks at the same position. An old tick must
// never shorten a newly started light, door or lock interval.
final class BlockTimers {
    private static final Map<ServerLevel, Map<BlockPos, Long>> deadlines = new WeakHashMap<>();

    static void start(ServerLevel level, BlockPos pos, Block block, int ticks) {
        deadlines.computeIfAbsent(level, key -> new HashMap<>()).put(pos.immutable(), level.getGameTime() + ticks);
        level.scheduleTick(pos, block, ticks);
    }

    static void cancel(ServerLevel level, BlockPos pos) {
        var timers = deadlines.get(level);
        if (timers != null) timers.remove(pos);
    }

    static boolean expired(ServerLevel level, BlockPos pos, Block block) {
        var timers = deadlines.get(level);
        if (timers == null || !timers.containsKey(pos)) return true;
        long remaining = timers.get(pos) - level.getGameTime();
        if (remaining > 0) {
            level.scheduleTick(pos, block, (int) remaining);
            return false;
        }
        timers.remove(pos);
        return true;
    }
}
