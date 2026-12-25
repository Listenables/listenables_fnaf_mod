package project.listenables.fnaf.block;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;

public final class ModBlocks {
    private static final List<DyeColor> CREATIVE_COLORS = List.of(
            DyeColor.WHITE, DyeColor.LIGHT_GRAY, DyeColor.GRAY, DyeColor.BLACK,
            DyeColor.BROWN, DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW,
            DyeColor.LIME, DyeColor.GREEN, DyeColor.CYAN, DyeColor.LIGHT_BLUE,
            DyeColor.BLUE, DyeColor.PURPLE, DyeColor.MAGENTA, DyeColor.PINK);

    public static final int LIGHT_TICKS = 196;

    // Installed by the client entrypoint. Dedicated servers never load sound engine classes.
    public static java.util.function.Consumer<net.minecraft.core.BlockPos> playPanelBuzz = pos -> {};

    public static final List<Block> ALL;
    public static final Block CHECKERED_WALL_LIGHT_GRAY;

    public static final Block KITCHEN_DOOR = register("kitchen_door", p -> new ShowDoorBlock(p, false));
    public static final Block SECURITY_DOOR = register("security_door", p -> new ShowDoorBlock(p, true));
    public static final Block PANEL = register("wall_mounted_buttons", PanelBlock::new);

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory) {
        var id = ListenableSFiveNightsAtFreddyS.id(name);
        var properties = BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE)
                .strength(2.0F, 30.0F).setId(ResourceKey.create(Registries.BLOCK, id));
        var block = Registry.register(BuiltInRegistries.BLOCK, id, factory.apply(properties));
        var item = new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))
                .useBlockDescriptionPrefix();
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, item));
        return block;
    }

    private static final class TileStairs extends StairBlock {
        TileStairs(Block floor, BlockBehaviour.Properties properties) {
            super(floor.defaultBlockState(), properties);
        }
    }

    static {
        var walls = new ArrayList<Block>();
        var checkered = new EnumMap<DyeColor, Block>(DyeColor.class);
        var floors = new EnumMap<DyeColor, Block>(DyeColor.class);
        var stairs = new EnumMap<DyeColor, Block>(DyeColor.class);
        var slabs = new EnumMap<DyeColor, Block>(DyeColor.class);

        walls.add(register("basic_wall", Block::new));
        walls.add(register("basic_wall_sand", Block::new));
        for (var dye : DyeColor.values()) {
            checkered.put(dye, register("checkered_wall_" + dye.getName(), Block::new));
        }
        CHECKERED_WALL_LIGHT_GRAY = checkered.get(DyeColor.LIGHT_GRAY);
        for (var dye : DyeColor.values()) {
            String color = dye.getName();
            Block floor = register("tiled_floor_" + color, Block::new);
            floors.put(dye, floor);
            slabs.put(dye, register("tiled_slab_" + color, SlabBlock::new));
            stairs.put(dye, register("tiled_stairs_" + color, properties -> new TileStairs(floor, properties)));
        }

        // Creative inventory order is independent of registration order.
        var ordered = new ArrayList<>(walls);
        for (var group : List.of(checkered, floors, stairs, slabs)) {
            for (var color : CREATIVE_COLORS) ordered.add(group.get(color));
        }
        ordered.addAll(List.of(KITCHEN_DOOR, SECURITY_DOOR, PANEL));
        ALL = List.copyOf(ordered);
    }

    public static void initialize() {
        // Loading this class registers the blocks before the creative tabs.
    }

    private ModBlocks() {}
}
