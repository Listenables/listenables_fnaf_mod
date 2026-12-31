package project.listenables.fnaf.block;

import java.util.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;
import net.minecraft.core.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.*;

final class PartyTable extends Block {
    private static final Map<Direction, BooleanProperty> EDGES = new EnumMap<>(Direction.class);
    static {
        EDGES.put(Direction.NORTH, NORTH);
        EDGES.put(Direction.SOUTH, SOUTH);
        EDGES.put(Direction.EAST, EAST);
        EDGES.put(Direction.WEST, WEST);
    }
    private static final VoxelShape TOP = box(0, 13, 0, 16, 16, 16);

    PartyTable(Properties p) {
        super(p.noOcclusion());
        BlockState state = defaultBlockState();
        for (var edge : EDGES.values()) state = state.setValue(edge, false);
        registerDefaultState(state);
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        EDGES.values().forEach(edge -> b.add(edge));
    }

    @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return TOP;
    }

    // A seam is persistent even if the adjacent tables would fit after a later edit.
    private static boolean fits(LevelReader level, BlockPos start, Set<BlockPos> members) {
        var queue = new ArrayDeque<BlockPos>();
        queue.add(start);
        while (!queue.isEmpty()) {
            var pos = queue.remove();
            if (members.contains(pos)) continue;
            if (!level.hasChunkAt(pos)) return false;
            var state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof PartyTable)) continue;
            for (var other : members)
                if (Math.abs(pos.getX()-other.getX()) > 2 || Math.abs(pos.getZ()-other.getZ()) > 2) return false;
            members.add(pos);
            EDGES.forEach((d, edge) -> { if (state.getValue(edge)) queue.add(pos.relative(d)); });
        }
        return true;
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        var state = defaultBlockState();
        if (ctx.isSecondaryUseActive()) return state;
        var pos = ctx.getClickedPos();
        var members = new HashSet<BlockPos>();
        members.add(pos);
        var order = new LinkedHashSet<Direction>();
        if (ctx.getClickedFace().getAxis().isHorizontal()) order.add(ctx.getClickedFace().getOpposite());
        order.addAll(EDGES.keySet());
        for (var d : order) {
            var candidate = new HashSet<>(members);
            if (!fits(ctx.getLevel(), pos.relative(d), candidate)) continue;
            // Do not bridge a manually separated seam by placing around it.
            boolean seam = false;
            for (var added : candidate) {
                if (members.contains(added)) continue;
                for (var side : order) {
                    var neighbor = added.relative(side);
                    if (!neighbor.equals(pos) && members.contains(neighbor)) seam = true;
                }
            }
            if (!seam) members = candidate;
        }
        for (var d : order) state = state.setValue(EDGES.get(d), members.contains(pos.relative(d)));
        return state;
    }

    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (old.is(this) || level.isClientSide()) return;
        EDGES.forEach((d, edge) -> {
            if (!state.getValue(edge)) return;
            var next = pos.relative(d);
            var neighbor = level.getBlockState(next);
            if (neighbor.getBlock() instanceof PartyTable)
                level.setBlock(next, neighbor.setValue(EDGES.get(d.getOpposite()), true), UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
        });
    }

    @Override protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
            BlockPos pos, Direction d, BlockPos next, BlockState neighbor, RandomSource random) {
        return EDGES.containsKey(d) && !(neighbor.getBlock() instanceof PartyTable)
                ? state.setValue(EDGES.get(d), false) : state;
    }
}
