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
    private static final int WARNING_TICKS = 10;
    private final boolean warning;
    private int remaining;

    static void play(BlockPos origin) {
        play(origin, false);
    }

    static void warn(BlockPos origin) {
        play(origin, true);
    }

    private static void play(BlockPos origin, boolean warning) {
        Minecraft client = Minecraft.getInstance();
        var level = client.level;
        if (level == null) return;
        BlockPos pos = origin.immutable();
        client.getSoundManager().play(new PanelBuzz(pos, () ->
                client.level == level && level.hasChunkAt(pos)
                        ? level.getBlockState(pos) : Blocks.AIR.defaultBlockState(), warning));
    }

    PanelBuzz(BlockPos pos, Supplier<BlockState> panel) {
        this(pos, panel, false);
    }

    PanelBuzz(BlockPos pos, Supplier<BlockState> panel, boolean warning) {
        super(ModSounds.LIGHT_ON, SoundSource.BLOCKS, RandomSource.create());
        this.panel = panel;
        this.warning = warning;
        remaining = warning ? WARNING_TICKS : ModBlocks.LIGHT_TICKS;
        if (warning) volume = 0.6f;
        x = pos.getX() + 0.5;
        y = pos.getY() + 0.5;
        z = pos.getZ() + 0.5;
    }

    @Override public void tick() {
        // Stop this instance only. A nearby panel may still be on.
        var state = panel.get();
        boolean active = warning ? ModBlocks.breakerOn(state)
                : state.is(ModBlocks.PANEL) && state.getValue(BlockStateProperties.LIT);
        if (--remaining <= 0 || !active) stop();
    }
}
