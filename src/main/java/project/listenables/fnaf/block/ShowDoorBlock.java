package project.listenables.fnaf.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import project.listenables.fnaf.sound.ModSounds;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

final class ShowDoorBlock extends Block {
    static final IntegerProperty PART = IntegerProperty.create("section", 0, 2);
    private static final BooleanProperty LINKED = BooleanProperty.create("linked");
    private static final BooleanProperty RIGHT = BooleanProperty.create("right");
    private static final BooleanProperty TIMED = BooleanProperty.create("timed");
    private final boolean security;

    ShowDoorBlock(Properties properties, boolean security) {
        super(properties.noOcclusion());
        this.security = security;
        registerDefaultState(defaultBlockState().setValue(PART, 0).setValue(OPEN, false)
                .setValue(LINKED, false).setValue(RIGHT, false).setValue(POWERED, false).setValue(TIMED, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HORIZONTAL_FACING, PART, OPEN, POWERED, RIGHT, LINKED, TIMED);
    }

    static VoxelShape plate(Direction facing, double bottom, double thickness) {
        return switch (facing) {
            case NORTH -> box(0, bottom, 0, 16, 16, thickness);
            case SOUTH -> box(0, bottom, 16-thickness, 16, 16, 16);
            case EAST -> box(16-thickness, bottom, 0, 16, 16, 16);
            default -> box(0, bottom, 0, thickness, 16, 16);
        };
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        Direction face = state.getValue(HORIZONTAL_FACING);
        if (!state.getValue(OPEN)) return plate(face, 0, 4);
        if (security) return state.getValue(PART) == 2 ? plate(face, 14, 4) : Shapes.empty();
        return plate(state.getValue(RIGHT) ? face.getCounterClockWise() : face.getClockWise(), 0, 4);
    }

    @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return security && state.getValue(OPEN) ? Shapes.empty() : getShape(state, world, pos, context);
    }

    @Override protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState support = level.getBlockState(below);
        int section = state.getValue(PART);
        return section == 0 ? support.isFaceSturdy(level, below, Direction.UP)
                : support.is(this) && support.getValue(PART) == section - 1;
    }

    @Override protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
            BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        // Only the base drops an item. The removal hook clears the other two sections.
        if (direction == Direction.DOWN && state.getValue(PART) == 0 && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighbor, random);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!canSurvive(defaultBlockState(), level, pos) || pos.getY() + 2 > level.getMaxY()
                || !level.getBlockState(pos.above()).canBeReplaced(context)
                || !level.getBlockState(pos.above(2)).canBeReplaced(context)) return null;
        return defaultBlockState().setValue(HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!(level instanceof ServerLevel server)) return;
        for (int i = 1; i <= 2; i++) level.setBlock(pos.above(i), state.setValue(PART, i), UPDATE_CLIENTS);
        update(server, pos, Action.SYNC);
    }

    static BlockPos base(BlockPos pos, BlockState state) { return pos.below(state.getValue(PART)); }

    @Override protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        BlockPos base = base(pos, state);
        BlockTimers.cancel(level, base);
        for (int i = 0; i < 3; i++) {
            BlockPos part = base.above(i);
            BlockState other = level.getBlockState(part);
            if (other.is(this) && other.getValue(PART) == i) level.removeBlock(part, false);
        }
        if (security) { Power.get(level).remove(level,base); PanelBlock.clearIndicators(level, base); }
        super.affectNeighborsAfterRemoval(state, level, pos, moved);
    }

    @Override protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block source, Orientation orientation, boolean moved) {
        if (!(level instanceof ServerLevel server)) return;
        if (state.getValue(PART) == 0 && !canSurvive(state, level, pos)) {
            server.destroyBlock(pos, true);
            return;
        }
        update(server, base(pos, state), Action.SYNC);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) update(server, base(pos, state), Action.CLICK);
        return InteractionResult.SUCCESS;
    }

    enum Action { SYNC, CLICK, BUTTON, TIMEOUT }

    List<BlockPos> group(ServerLevel level, BlockPos base, BlockState state) {
        Direction side = state.getValue(HORIZONTAL_FACING).getClockWise();
        for (boolean right : new boolean[]{state.getValue(RIGHT), !state.getValue(RIGHT)}) {
            BlockPos other = base.relative(right ? side : side.getOpposite());
            BlockState neighbor = level.getBlockState(other);
            if (!neighbor.is(this) || neighbor.getValue(PART) != 0 ||
                    neighbor.getValue(HORIZONTAL_FACING) != state.getValue(HORIZONTAL_FACING)) continue;
            if (neighbor.getValue(LINKED) && neighbor.getValue(RIGHT) == right) continue;
            return right ? List.of(base, other) : List.of(other, base);
        }
        return List.of(base);
    }

    void update(ServerLevel level, BlockPos base, Action action) {
        BlockState state = level.getBlockState(base);
        if (!state.is(this) || state.getValue(PART) != 0) return;
        List<BlockPos> doors = group(level, base, state);
        boolean powered = false, wasPowered = false, timed = false, open = false;
        for (BlockPos door : doors) {
            BlockState bottom = level.getBlockState(door);
            wasPowered |= bottom.getValue(POWERED);
            timed |= bottom.getValue(TIMED);
            open |= bottom.getValue(OPEN);
            for (int i = 0; i < 3; i++) {
                BlockState section = level.getBlockState(door.above(i));
                if (!section.is(this) || section.getValue(PART) != i) return;
                powered |= level.hasNeighborSignal(door.above(i));
            }
        }
        var panels = security ? PanelBlock.connected(level, doors) : List.<BlockPos>of();
        boolean wasOpen = state.getValue(OPEN);
        if (security && doors.stream().anyMatch(p -> !Power.get(level).supplied(level,p,true))) {
            open=true;
            timed=false;
        } else if (!panels.isEmpty()) {
            if (action == Action.CLICK) return;
            open = powered || action == Action.TIMEOUT || (action == Action.BUTTON ? !wasOpen : !timed);
            if (!open && !timed) {
                for (BlockPos door : doors) BlockTimers.start(level, door, this, 200);
            }
            timed = !open;
        } else {
            if (timed || security && powered) open = true;
            else if (action == Action.CLICK) open = !wasOpen;
            else if (powered != wasPowered) open = powered;
            timed = false;
        }
        for (BlockPos door : doors) {
            if (!timed) BlockTimers.cancel(level, door);
            BlockState next = level.getBlockState(door).setValue(OPEN, open).setValue(POWERED, powered)
                    .setValue(TIMED, timed).setValue(LINKED, doors.size() == 2)
                    .setValue(RIGHT, doors.size() == 2 && door.equals(doors.getFirst()));
            for (int i = 0; i < 3; i++) level.setBlock(door.above(i), next.setValue(PART, i), UPDATE_CLIENTS);
        }
        for (BlockPos panel : panels) {
            PanelBlock.indicate(level, panel, !open);
            if (action == Action.TIMEOUT && !powered) PanelBlock.lock(level, panel, 300);
        }
        if (wasOpen != open) level.playSound(null, base, security ? ModSounds.SECURITY_DOOR :
                (open ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE), SoundSource.BLOCKS, 1, 1);
    }

    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(TIMED) && BlockTimers.expired(level, pos, this)) update(level, pos, Action.TIMEOUT);
    }
}
