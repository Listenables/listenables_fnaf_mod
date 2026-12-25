package project.listenables.fnaf.client;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import project.listenables.fnaf.block.ModBlocks;
import project.listenables.fnaf.sound.ModSounds;

final class PanelBuzz extends AbstractTickableSoundInstance {
    private final Supplier<BlockState> panel;
    private int remaining = ModBlocks.LIGHT_TICKS;

    static void play(BlockPos origin) {
        Minecraft client = Minecraft.getInstance();
        var level = client.level;
        if (level == null) return;
        BlockPos pos = origin.immutable();
        client.getSoundManager().play(new PanelBuzz(pos, () ->
                client.level == level && level.hasChunkAt(pos)
                        ? level.getBlockState(pos) : Blocks.AIR.defaultBlockState()));
    }

    PanelBuzz(BlockPos pos, Supplier<BlockState> panel) {
        super(ModSounds.LIGHT_ON, SoundSource.BLOCKS, RandomSource.create());
        this.panel = panel;
        x = pos.getX() + 0.5;
        y = pos.getY() + 0.5;
        z = pos.getZ() + 0.5;
    }

    @Override public void tick() {
        // Stop this instance only. A nearby panel may still be on.
        var state = panel.get();
        if (--remaining <= 0 || !state.is(ModBlocks.PANEL) || !state.getValue(BlockStateProperties.LIT)) stop();
    }
}
