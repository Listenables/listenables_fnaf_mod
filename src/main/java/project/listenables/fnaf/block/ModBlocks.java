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
import net.minecraft.world.level.block.sounds.BlockSoundSets;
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
    public static java.util.function.Consumer<net.minecraft.core.BlockPos> playBreakerBuzz = pos -> {};
    public static boolean breakerOn(net.minecraft.world.level.block.state.BlockState state) {
        return state.is(BREAKER) && state.getValue(PowerBlock.Breaker.MODE) == 1;
    }

    public static java.util.function.Consumer<net.minecraft.core.BlockPos> playPanelBuzz = pos -> {};

    public static final List<Block> ALL;
    public static final Block CHECKERED_WALL_LIGHT_GRAY;

    public static final Block KITCHEN_DOOR = register("kitchen_door", p -> new ShowDoorBlock(p, false));
    public static final Block EMPLOYEE_DOOR = register("employee_only_door", p -> new ShowDoorBlock(p, false));
    public static final Block GLASS_DOOR = register("glass_entrance_door", p -> new ShowDoorBlock(p, false));
    public static final Block SECURITY_DOOR = register("security_door", p -> new ShowDoorBlock(p, true));
    public static final Block PANEL = register("wall_mounted_buttons", PanelBlock::new);

    public static final Block BREAKER = register("wall_mounted_breaker_switch", PowerBlock.Breaker::new);
    public static final Block CREATIVE_BREAKER = register("creative_wall_mounted_breaker_switch", PowerBlock.Breaker::new);
    public static final Block LAMP = register("ceiling_lamp", PowerBlock.Lamp::new);
    public static final Block RECESSED = register("recessed_light", PowerBlock.Lamp::new);
    public static final Block PAPER = register("scattered_paper", DisplayBlock::new);
    public static final Block CUP = register("fazbear_cup", DisplayBlock::new);
    public static final Block PLATE = register("plastic_plate", DisplayBlock::new);
    public static final Block STAND = register("pizza_serving_stand", DisplayBlock::new);
    public static final Block PLUSH = register("player_plushie", DisplayBlock::new);
    public static final Block PIZZA = register("wall_decor_pizza", DisplayBlock::new);
    public static final List<Block> DISPLAYS = List.of(PAPER, CUP, PLATE, STAND, PLUSH, PIZZA);

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory) {
        var id = ListenableSFiveNightsAtFreddyS.id(name);
        var sounds = switch (name) {
            case "player_plushie", "scattered_paper" -> BlockSoundSets.WOOL;
            case "party_table_plain", "party_table_colorful", "party_table_pastel",
                    "wall_decor_pizza", "fazbear_cup", "plastic_plate" -> BlockSoundSets.WOOD;
            case "creative_wall_mounted_breaker_switch", "wall_mounted_breaker_switch",
                    "recessed_light", "ceiling_lamp", "pizza_serving_stand", "wall_mounted_buttons",
                    "kitchen_door", "employee_only_door", "glass_entrance_door", "security_door" -> BlockSoundSets.METAL;
            default -> BlockSoundSets.DEEPSLATE;
        };
        var properties = BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(sounds)
                .strength(2.0F, 30.0F).setId(ResourceKey.create(Registries.BLOCK, id));
        var block = Registry.register(BuiltInRegistries.BLOCK, id, factory.apply(properties));
        var item = new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))
                .useBlockDescriptionPrefix();
        Registry.register(BuiltInRegistries.ITEM, id, block instanceof DisplayBlock ? new DisplayBlock.Placer(block, item) : new BlockItem(block, item));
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

        for (String base : List.of("basic_wall", "basic_wall_sand", "limestone_bricks")) {
            Block full = register(base, Block::new);
            String stem = base.equals("limestone_bricks") ? "limestone_brick" : base;
            walls.add(full);
            walls.add(register(stem + "_slab", SlabBlock::new));
            walls.add(register(stem + "_stairs", p -> new TileStairs(full, p)));
        }
        for (String material : List.of("sand", "limestone")) {
            for (var dye : CREATIVE_COLORS)
                walls.add(register("checkered_wall_" + material + "_" + dye.getName(), Block::new));
        }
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
        var pairedSlabs = new ArrayList<Block>();
        var pairedStairs = new ArrayList<Block>();
        for (int i = 0; i < CREATIVE_COLORS.size(); i++) {
            for (int j = i + 1; j < CREATIVE_COLORS.size(); j++) {
                String pair = CREATIVE_COLORS.get(i).getName() + "_" + CREATIVE_COLORS.get(j).getName();
                Block floor = register("tiled_floor_" + pair, Block::new);
                ordered.add(floor);
                pairedSlabs.add(register("tiled_slab_" + pair, SlabBlock::new));
                pairedStairs.add(register("tiled_stairs_" + pair, p -> new TileStairs(floor, p)));
            }
        }
        ordered.addAll(pairedStairs);
        ordered.addAll(pairedSlabs);
        ordered.addAll(List.of(KITCHEN_DOOR, EMPLOYEE_DOOR, GLASS_DOOR, SECURITY_DOOR, PANEL));
        for (String style : List.of("plain", "colorful", "pastel"))
            ordered.add(register("party_table_" + style, PartyTable::new));
        ordered.addAll(DISPLAYS);
        ordered.addAll(List.of(BREAKER, CREATIVE_BREAKER, LAMP, RECESSED));
        ALL = List.copyOf(ordered);
    }

    public static void initialize() {
        java.util.Objects.requireNonNull(DisplayData.TYPE);
        Power.initialize();
    }

    private ModBlocks() {}
}
