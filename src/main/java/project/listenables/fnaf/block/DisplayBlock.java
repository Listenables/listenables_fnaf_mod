package project.listenables.fnaf.block;

import net.minecraft.core.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import project.listenables.fnaf.WorldSettings.Option;
import project.listenables.fnaf.item.ModItems;

final class DisplayBlock extends Block implements EntityBlock {
    private static final Direction[] SIDES = {Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
    private static final VoxelShape[] QUADS = new VoxelShape[20];
    static {
        for (int i=0; i<20; i++) {
            int u=(i&1)*8, v=(i&2)*4;
            QUADS[i] = switch (i/4) {
                case 0 -> box(u,0,v,u+8,1,v+8);
                case 1 -> box(u,v,0,u+8,v+8,1);
                case 2 -> box(u,v,15,u+8,v+8,16);
                case 3 -> box(0,v,u,1,v+8,u+8);
                default -> box(15,v,u,16,v+8,u+8);
            };
        }
    }
    DisplayBlock(Properties p) { super(p.noCollision().noOcclusion().dynamicShape().strength(0.2f)); }
    @Override public DisplayData newBlockEntity(BlockPos pos, BlockState state) { return new DisplayData(pos, state); }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }

    private static boolean supported(Level l, BlockPos p, Direction side) {
        var behind = p.relative(side);
        var s = l.getBlockState(behind);
        return !(s.getBlock() instanceof ShowDoorBlock) && s.isFaceSturdy(l, behind, side.getOpposite());
    }

    private static int quadrant(BlockPos pos, Direction side, Vec3 hit) {
        var v = hit.subtract(Vec3.atCenterOf(pos));
        for (int i=0; i<SIDES.length; i++) if (side == SIDES[i])
            return 1 << (4*i + ((i>=3 ? v.z : v.x) >= 0 ? 1 : 0) + ((i==0 ? v.z : v.y) >= 0 ? 2 : 0));
        return 0;
    }

    @Override protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        if (!(level.getBlockEntity(pos) instanceof DisplayData data)) return Shapes.empty();
        if (this == ModBlocks.PAPER) {
            var shape = Shapes.empty();
            for (int i=0; i<20; i++) if ((data.papers & (1<<i))!=0) shape = Shapes.or(shape, QUADS[i]);
            return shape;
        }
        if (this == ModBlocks.PIZZA) return switch (data.rotation/4) {
            case 0 -> box(2,2,14,14,14,16);
            case 1 -> box(0,2,2,2,14,14);
            case 2 -> box(2,2,0,14,14,2);
            default -> box(14,2,2,16,14,14);
        };
        int r = this==ModBlocks.CUP ? 2 : this==ModBlocks.PLATE ? 4 : 6;
        int h = this==ModBlocks.CUP ? 8 : this==ModBlocks.PLATE ? 1 : this==ModBlocks.STAND ? 6 : 15;
        return box(8+data.x-r,0,8+data.z-r,8+data.x+r,h,8+data.z+r);
    }

    @Override protected void neighborChanged(BlockState s, Level l, BlockPos p, Block b, Orientation o, boolean moved) {
        if (l.isClientSide() || !(l.getBlockEntity(p) instanceof DisplayData data)) return;
        if (this != ModBlocks.PAPER) {
            Direction side = this==ModBlocks.PIZZA ? SIDES[new int[]{2,3,1,4}[data.rotation/4]] : Direction.DOWN;
            if (!supported(l,p,side)) l.destroyBlock(p,true);
            return;
        }
        int old = data.papers;
        for (int i=0; i<5; i++) if (!supported(l,p,SIDES[i])) data.papers &= ~(15<<(4*i));
        if (old == data.papers) return;
        if (data.papers == 0) {
            data.papers = old;
            l.destroyBlock(p,true);
        } else {
            popResource(l,p,new ItemStack(this,Integer.bitCount(old ^ data.papers)));
            data.sync();
        }
    }

    static final class Placer extends BlockItem {
        Placer(Block block, Item.Properties props) { super(block,props); }
        @Override public InteractionResult place(BlockPlaceContext ctx) {
            BlockPos p = ctx.getClickedPos();
            Level l = ctx.getLevel();
            Direction side = ctx.getClickedFace().getOpposite();
            var item = getBlock();
            if (item!=ModBlocks.PAPER && item!=ModBlocks.PIZZA) side=Direction.DOWN;
            if (side==Direction.UP || (item==ModBlocks.PIZZA && side==Direction.DOWN) || !supported(l,p,side))
                return InteractionResult.FAIL;
            int bit = quadrant(p,side,ctx.getClickLocation());
            if (item==ModBlocks.PAPER && l.getBlockState(p).is(item) && l.getBlockEntity(p) instanceof DisplayData data) {
                if ((data.papers & bit)!=0 || ctx.getPlayer()==null || !ctx.getPlayer().mayBuild()) return InteractionResult.FAIL;
                if (!l.isClientSide()) {
                    data.papers |= bit;
                    data.sync();
                    ctx.getItemInHand().consume(1,ctx.getPlayer());
                    l.playSound(null,p,SoundEvents.ITEM_FRAME_ADD_ITEM,SoundSource.BLOCKS);
                }
                return InteractionResult.SUCCESS;
            }
            var result = super.place(ctx);
            if (result.consumesAction() && !l.isClientSide() && l.getBlockEntity(p) instanceof DisplayData data) {
                if (item==ModBlocks.PAPER) data.papers=bit;
                else if (item==ModBlocks.PIZZA) {
                    data.rotation = switch (side) {case SOUTH -> 0; case WEST -> 4; case NORTH -> 8; default -> 12;};
                    if (Option.RANDOM_WALL_DECOR.enabled(l)) data.variant=l.getRandom().nextInt(5);
                } else {
                    var v=ctx.getClickLocation().subtract(Vec3.atCenterOf(p));
                    int offset = item==ModBlocks.STAND ? 0 : item==ModBlocks.PLUSH ? 2 : 4;
                    data.x = Math.abs(v.x)<0.167 ? 0 : v.x<0 ? -offset : offset;
                    data.z = Math.abs(v.z)<0.167 ? 0 : v.z<0 ? -offset : offset;
                    data.rotation = Math.round(ctx.getRotation()/22.5f)&15;
                }
                data.sync();
            }
            return result;
        }
    }

    @Override protected InteractionResult useItemOn(ItemStack stack, BlockState s, Level l, BlockPos p,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (this!=ModBlocks.PLATE && this!=ModBlocks.STAND) return InteractionResult.PASS;
        if (this==ModBlocks.STAND && !ModItems.SLICES.contains(stack.getItem())) return InteractionResult.PASS;
        if (!(l.getBlockEntity(p) instanceof DisplayData data)) return InteractionResult.FAIL;
        for (int i=0; i<(this==ModBlocks.PLATE?1:4); i++) if (data.items[i].isEmpty()) {
            if (!l.isClientSide()) {
                data.items[i]=stack.copyWithCount(1);
                stack.consume(1,player);
                data.sync();
                l.playSound(null,p,SoundEvents.ITEM_FRAME_ADD_ITEM,SoundSource.BLOCKS);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level l, BlockPos p, Player player, BlockHitResult hit) {
        if (l.isClientSide()) return InteractionResult.SUCCESS;
        if (!(l.getBlockEntity(p) instanceof DisplayData data)) return InteractionResult.PASS;
        if (this==ModBlocks.PAPER) {
            if (!player.isShiftKeyDown()) return InteractionResult.PASS;
            int bit=quadrant(p,hit.getDirection().getOpposite(),hit.getLocation());
            if ((data.papers & bit)==0) return InteractionResult.PASS;
            data.papers ^= bit;
            if (!player.isCreative() && !player.addItem(new ItemStack(this))) popResource(l,p,new ItemStack(this));
            if (data.papers==0) l.removeBlock(p,false);
            else data.sync();
        } else if (player.isShiftKeyDown() && Option.DECORATION_ROTATION.enabled(l)) {
            if (this==ModBlocks.PIZZA) data.tilt=(data.tilt+1)&15;
            else data.rotation=(data.rotation+1)&15;
            l.playSound(null,p,SoundEvents.ITEM_FRAME_ROTATE_ITEM,SoundSource.BLOCKS);
            data.sync();
        } else if (Option.TAKE_FOOD.enabled(l)) {
            for (int i=0;i<4;i++) if (!data.items[i].isEmpty()) {
                if (!player.addItem(data.items[i])) popResource(l,p,data.items[i]);
                data.items[i]=ItemStack.EMPTY;
                data.sync();
                l.playSound(null,p,SoundEvents.ITEM_FRAME_REMOVE_ITEM,SoundSource.BLOCKS);
                break;
            }
        }
        return InteractionResult.SUCCESS;
    }
}
