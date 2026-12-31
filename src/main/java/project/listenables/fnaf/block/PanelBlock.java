package project.listenables.fnaf.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import project.listenables.fnaf.sound.ModSounds;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.redstone.Orientation;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

final class PanelBlock extends Block {
    private static final int START_BUZZ = 1;

    @Override protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int event, int data) {
        if (event != START_BUZZ) return super.triggerEvent(state, level, pos, event, data);
        if (level.isClientSide()) ModBlocks.playPanelBuzz.accept(pos);
        return state.getValue(LIT);
    }

    static final BooleanProperty DIM = BooleanProperty.create("dim");
    private static final BooleanProperty LOCKED = BooleanProperty.create("locked");
    PanelBlock(Properties properties) {
        super(properties.noOcclusion().noCollision().lightLevel(s -> s.getValue(LIT) ? (s.getValue(DIM) ? 3 : 15) : 0));
        registerDefaultState(defaultBlockState().setValue(LIT, false).setValue(POWERED, false).setValue(LOCKED, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HORIZONTAL_FACING, LIT, POWERED, LOCKED, DIM);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        return face.getAxis().isHorizontal() ? defaultBlockState().setValue(HORIZONTAL_FACING, face) : null;
    }

    @Override protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction face = state.getValue(HORIZONTAL_FACING);
        BlockPos support = pos.relative(face.getOpposite());
        return level.getBlockState(support).isFaceSturdy(level, support, face);
    }

    @Override protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, Orientation orientation, boolean moved) {
        if (!level.isClientSide() && !canSurvive(state, level, pos)) level.destroyBlock(pos, true);
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(HORIZONTAL_FACING)) {
            case NORTH -> box(5, 3, 14, 11, 13, 16);
            case SOUTH -> box(5, 3, 0, 11, 13, 2);
            case EAST -> box(0, 3, 5, 2, 13, 11);
            default -> box(14, 3, 5, 16, 13, 11);
        };
    }

    private static BlockPos find(ServerLevel level, BlockPos pos, BlockState panel) {
        Direction face = panel.getValue(HORIZONTAL_FACING);
        Direction side = face.getAxis() == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH;
        for (int distance = 1; distance <= 2; distance++) {
            for (int depth = 0; depth <= 1; depth++) {
                for (int sign : new int[]{-1, 1}) {
                    BlockPos check = pos.relative(side, distance * sign).relative(face, -depth);
                    BlockState state = level.getBlockState(check);
                    if (state.is(ModBlocks.SECURITY_DOOR)) return ShowDoorBlock.base(check, state);
                }
            }
        }
        return null;
    }

    static Set<BlockPos> connected(ServerLevel level, List<BlockPos> doors) {
        Set<BlockPos> panels = new HashSet<>();
        for (BlockPos base : doors) {
            var remote=Power.get(level).panel(base);
            if (remote!=null && level.hasChunkAt(remote) && level.getBlockState(remote).is(ModBlocks.PANEL)) panels.add(remote);
            for (BlockPos pos : BlockPos.betweenClosed(base.offset(-2, 0, -2), base.offset(2, 2, 2))) {
                BlockState state = level.getBlockState(pos);
                if (!state.is(ModBlocks.PANEL)) continue;
                if (!Power.get(level).doors(level,pos).isEmpty()) continue;
                BlockPos target = find(level, pos, state);
                if (target != null && doors.contains(target)) panels.add(pos.immutable());
            }
        }
        return panels;
    }

    static void clearIndicators(ServerLevel level, BlockPos base) {
        BlockTimers.cancel(level, base);
        for (BlockPos pos : BlockPos.betweenClosed(base.offset(-2, 0, -2), base.offset(2, 2, 2))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(ModBlocks.PANEL)) {
                BlockPos door = find(level, pos, state);
                indicate(level, pos, door != null && !level.getBlockState(door).getValue(OPEN));
            }
        }
    }

    static void indicate(ServerLevel level, BlockPos pos, boolean closed) {
        level.setBlock(pos, level.getBlockState(pos).setValue(POWERED, closed), UPDATE_CLIENTS);
    }

    private static void control(ServerLevel level, BlockPos pos, BlockState state, Player player) {
        var targets=Power.get(level).doors(level,pos);
        if (!targets.isEmpty()) {
            var doorBlock=(ShowDoorBlock)ModBlocks.SECURITY_DOOR;
            while (!targets.isEmpty()) {
                var base=targets.iterator().next();
                targets.removeAll(doorBlock.group(level,base,level.getBlockState(base)));
                doorBlock.update(level,base,player==null?ShowDoorBlock.Action.SYNC:ShowDoorBlock.Action.BUTTON);
            }
            return;
        }
        BlockPos door = find(level, pos, state);
        if (door != null) {
            ((ShowDoorBlock) ModBlocks.SECURITY_DOOR).update(level, door,
                    player == null ? ShowDoorBlock.Action.SYNC : ShowDoorBlock.Action.BUTTON);
        } else if (player != null) {
            indicate(level, pos, false);
            player.sendSystemMessage(Component.translatable("message.listenables_fnaf.panel.no_door"));
        }
    }

    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (level instanceof ServerLevel server && !old.is(this)) control(server, pos, state, null);
    }

    @Override protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        BlockTimers.cancel(level, pos);
        Power.get(level).remove(level,pos);
        control(level, pos, state, null);
        super.affectNeighborsAfterRemoval(state, level, pos, moved);
    }

    static void lock(ServerLevel level, BlockPos pos, int ticks) {
        BlockState state = level.getBlockState(pos);
        if (state.getValue(LOCKED)) return;
        level.setBlock(pos, state.setValue(LIT, false).setValue(LOCKED, true), UPDATE_CLIENTS);
        Power.get(level).syncPanel(level,pos);
        BlockTimers.start(level, pos, state.getBlock(), ticks);
        level.playSound(null, pos, ModSounds.DISABLED, SoundSource.BLOCKS, 1, 1);
    }

    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!BlockTimers.expired(level, pos, this)) return;
        if (state.getValue(LIT)) lock(level, pos, Math.max(1,20*project.listenables.fnaf.WorldSettings.NumberRule.LIGHT_COOLDOWN.get(level)));
        else level.setBlock(pos, state.setValue(LOCKED, false), UPDATE_CLIENTS);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        Direction face = state.getValue(HORIZONTAL_FACING);
        var point = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        double across = (face.getAxis() == Direction.Axis.Z ? point.x : point.z) * 16;
        double y = point.y * 16;
        if (player.isShiftKeyDown() || face != hit.getDirection() || across < 6.25 || across > 9.75
                || y < 4 || y > 11.5 || (y > 7.5 && y < 8)) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            if (state.getValue(LOCKED) || !Power.get(server).supplied(server,pos,false)) level.playSound(null, pos, ModSounds.DISABLED, SoundSource.BLOCKS, 1, 1);
            else if (y >= 8) control(server, pos, state, player);
            else {
                level.setBlock(pos, state.cycle(LIT), UPDATE_CLIENTS);
                Power.get(server).syncPanel(server,pos);
                if (state.getValue(LIT)) BlockTimers.cancel(server, pos);
                else {
                    BlockTimers.start(server, pos, this, ModBlocks.LIGHT_TICKS);
                    level.blockEvent(pos, this, START_BUZZ, 0);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }
}
