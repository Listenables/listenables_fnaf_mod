package project.listenables.fnaf.block;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

abstract class PowerBlock extends Block {
    PowerBlock(Properties p) { super(p.noOcclusion()); }

    @Override protected void affectNeighborsAfterRemoval(BlockState s, ServerLevel l, BlockPos p, boolean moving) {
        Power.get(l).remove(l,p);
        super.affectNeighborsAfterRemoval(s,l,p,moving);
    }

    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player player, BlockHitResult hit) {
        if (l instanceof ServerLevel level) Power.get(level).toggle(level,p,player);
        return InteractionResult.SUCCESS;
    }

    static final class Breaker extends PowerBlock {
        static final int WARN = 1;

        @Override protected boolean triggerEvent(BlockState state, net.minecraft.world.level.Level level,
                                                 BlockPos pos, int event, int data) {
            if (event != WARN) return super.triggerEvent(state, level, pos, event, data);
            if (state.getValue(MODE) != 1) return false;
            if (level.isClientSide()) ModBlocks.playBreakerBuzz.accept(pos);
            return true;
        }

        static final IntegerProperty MODE = IntegerProperty.create("mode",0,2);
        Breaker(Properties p) { super(p.noCollision()); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
            b.add(HORIZONTAL_FACING,MODE);
        }
        @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            Direction d=ctx.getClickedFace();
            return d.getAxis().isHorizontal() ? defaultBlockState().setValue(HORIZONTAL_FACING,d).setValue(MODE,1) : null;
        }
        @Override protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
            var face=s.getValue(HORIZONTAL_FACING);
            var wall=p.relative(face.getOpposite());
            return l.getBlockState(wall).isFaceSturdy(l,wall,face);
        }
        @Override protected void neighborChanged(BlockState s, Level l, BlockPos p, Block b, Orientation o, boolean moved) {
            if (!l.isClientSide() && !canSurvive(s,l,p)) l.destroyBlock(p,true);
        }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext ctx) {
            return switch(s.getValue(HORIZONTAL_FACING)) {
                case NORTH -> box(5,3,13,11,13,16);
                case SOUTH -> box(5,3,0,11,13,3);
                case EAST -> box(0,3,5,3,13,11);
                default -> box(13,3,5,16,13,11);
            };
        }
    }

    static final class Lamp extends PowerBlock {
        Lamp(Properties p) { super(p.lightLevel(s -> s.getValue(LIT) && !s.getValue(DOWN) ? 15 : 0)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
            b.add(UP,DOWN,LIT);
        }
        @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            var l=ctx.getLevel();
            return connected(defaultBlockState(),l,ctx.getClickedPos()).setValue(LIT,
                    l instanceof ServerLevel server && Power.get(server).supplied(server,ctx.getClickedPos(),false));
        }
        private BlockState connected(BlockState s, Level l, BlockPos p) {
            boolean chain=this==ModBlocks.LAMP;
            return s.setValue(UP,chain && l.getBlockState(p.above()).is(this))
                    .setValue(DOWN,chain && l.getBlockState(p.below()).is(this));
        }
        @Override protected void neighborChanged(BlockState s, Level l, BlockPos p, Block b, Orientation o, boolean moved) {
            if (!l.isClientSide()) l.setBlock(p,connected(s,l,p),UPDATE_CLIENTS);
        }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext ctx) {
            if (this!=ModBlocks.LAMP) return box(6,13,6,10,16,10);
            var wire=box(7,0,7,9,16,9);
            return s.getValue(DOWN) ? wire : Shapes.or(box(5,1,5,11,8,11),box(7,8,7,9,16,9));
        }
    }
}
