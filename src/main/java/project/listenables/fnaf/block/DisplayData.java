package project.listenables.fnaf.block;

import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.*;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import java.util.Set;

public final class DisplayData extends BlockEntity {
    public static final BlockEntityType<DisplayData> TYPE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ListenableSFiveNightsAtFreddyS.id("decoration"), new BlockEntityType<>(DisplayData::new, Set.copyOf(ModBlocks.DISPLAYS)));

    public final ItemStack[] items = {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
    public int x, z, rotation, tilt, variant, papers;

    public DisplayData(BlockPos pos, BlockState state) { super(TYPE, pos, state); }

    public void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("XOffset", x);
        out.putInt("ZOffset", z);
        out.putInt("Angle", rotation);
        out.putInt("Tilt", tilt);
        out.putInt("Variant", variant);
        out.putInt("Papers", papers);
        for (int i = 0; i < items.length; i++)
            if (!items[i].isEmpty()) out.store("Slot" + i, ItemStack.CODEC, items[i]);
    }

    @Override protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        x = Math.clamp(in.getIntOr("XOffset", 0), -4, 4);
        z = Math.clamp(in.getIntOr("ZOffset", 0), -4, 4);
        rotation = in.getIntOr("Angle", 0) & 15;
        tilt = in.getIntOr("Tilt",0) & 15;
        variant = Math.floorMod(in.getIntOr("Variant", 0), 5);
        papers = in.getIntOr("Papers", 0) & 0xfffff;
        for (int i = 0; i < items.length; i++)
            items[i] = in.read("Slot" + i, ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    @Override public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level == null || level.isClientSide()) return;
        for (var stack : items) if (!stack.isEmpty()) Block.popResource(level, pos, stack);
        if (Integer.bitCount(papers) > 1) Block.popResource(level, pos, new ItemStack(getBlockState().getBlock(), Integer.bitCount(papers)-1));
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider provider) { return saveWithoutMetadata(provider); }
}
