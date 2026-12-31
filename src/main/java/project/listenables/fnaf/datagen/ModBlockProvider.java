package project.listenables.fnaf.datagen;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import project.listenables.fnaf.WorldSettings;
import project.listenables.fnaf.block.ModBlocks;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static project.listenables.fnaf.ListenableSFiveNightsAtFreddyS.MOD_ID;

public final class ModBlockProvider implements DataProvider {
    private static final Gson GSON = new Gson();
    private static final String ASSETS = "assets/" + MOD_ID + "/";
    private static final String BLOCK = MOD_ID + ":block/";
    private static final List<String> FACES = List.of("north", "east", "south", "west");
    private static final List<Boolean> BOTH = List.of(false, true);
    private final FabricPackOutput output;
    private final Map<String, JsonElement> files = new LinkedHashMap<>();
    private final JsonObject geometry = read("geometry");

    public ModBlockProvider(FabricPackOutput output) { this.output = output; }

    @Override public String getName() { return "FNaF blocks, language and sounds"; }

    private static JsonObject read(String name) {
        Path path = Path.of(System.getProperty("listenables.datagen"), name + ".json");
        try (var reader = Files.newBufferedReader(path)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    private void emit(String path, Object value) {
        if (files.putIfAbsent(path, GSON.toJsonTree(value)) != null)
            throw new IllegalStateException("Duplicate generated file " + path);
    }

    @Override public CompletableFuture<?> run(CachedOutput cache) {
        files.clear();
        var names = read("en_us");
        var decor = read("decor");
        decor.entrySet().forEach(entry -> emit(ASSETS + entry.getKey(), entry.getValue()));
        var pickaxe = new ArrayList<String>();
        for (Block block : ModBlocks.ALL) {
            String id = BuiltInRegistries.BLOCK.getKey(block).getPath();
            pickaxe.add(MOD_ID + ":" + id);
            boolean flat = block == ModBlocks.PANEL || id.endsWith("_door");
            if (decor.has("blockstates/" + id)) {
                // Multipart models are supplied by the decoration geometry converter.
            } else if (block == ModBlocks.PANEL) panel(id);
            else if (flat) door(id, block == ModBlocks.SECURITY_DOOR);
            else if (id.startsWith("tiled_") || block instanceof SlabBlock || block instanceof StairBlock)
                tile(block, id, names);
            else {
                if (id.startsWith("checkered_wall_")) {
                    String end = id.startsWith("checkered_wall_sand_") ? "basic_wall_sand"
                            : id.startsWith("checkered_wall_limestone_") ? "limestone_bricks" : "basic_wall";
                    model(id, "cube_column", Map.of("side", BLOCK + id, "end", BLOCK + end));
                    String color = id.substring("checkered_wall_".length());
                    if (!names.has(block.getDescriptionId()))
                        names.addProperty(block.getDescriptionId(), "Checkered Wall (" + title(color) + ")");
                } else cube(id);
                states(id, Map.of("", variant(id, 0)));
            }
            if (flat) emit(ASSETS + "models/item/" + id, Map.of("parent", "minecraft:item/generated",
                    "textures", Map.of("layer0", MOD_ID + ":item/" + id)));
            emit(ASSETS + "items/" + id, Map.of("model", Map.of("type", "minecraft:model",
                    "model", (flat ? MOD_ID + ":item/" : BLOCK) + id)));
            loot(id, block instanceof SlabBlock);
        }
        emit("data/minecraft/tags/block/mineable/pickaxe", Map.of("replace", false, "values", pickaxe));
        for (var option : WorldSettings.Option.values()) {
            names.addProperty(option.rule.getDescriptionId() + ".description", option.description);
            names.addProperty(option.rule.getDescriptionId(), "FNaF • " + switch (option) {
                case ROAM -> "Roam at night";
                case AMBIENT -> "Nighttime ambient sounds";
                case NOTICE -> "Player detection sounds";
                case NIGHT_TRUCK -> "Allow the Hand Truck at night";
                case DEBUG -> "Debug messages";
                default -> title(option.name().toLowerCase(java.util.Locale.ROOT));
            });
        }
        for (var rule : WorldSettings.NumberRule.values()) {
            names.addProperty(rule.rule.getDescriptionId() + ".description", rule.description);
            names.addProperty(rule.rule.getDescriptionId(), "FNaF • " + title(rule.name().toLowerCase(java.util.Locale.ROOT)));
        }
        emit(ASSETS + "lang/en_us", names);
        var sounds = new JsonObject();
        read("sounds").entrySet().forEach(entry -> {
            String event = "listenables." + entry.getKey();
            if (!BuiltInRegistries.SOUND_EVENT.containsKey(project.listenables.fnaf.ListenableSFiveNightsAtFreddyS.id(event)))
                throw new IllegalStateException("Unregistered sound " + event);
            sounds.add(event, entry.getValue());
        });
        emit(ASSETS + "sounds", sounds);
        return CompletableFuture.allOf(files.entrySet().stream().map(entry -> DataProvider.saveStable(
                cache, entry.getValue(), output.getOutputFolder().resolve(entry.getKey() + ".json")))
                .toArray(CompletableFuture[]::new));
    }

    private void loot(String id, boolean slab) {
        String key = MOD_ID + ":" + id;
        var item = new JsonObject();
        item.addProperty("type", "minecraft:item");
        item.addProperty("name", key);
        if (slab) item.add("functions", GSON.toJsonTree(List.of(
                Map.of("function", "minecraft:set_count", "count", 2, "conditions", List.of(
                        Map.of("condition", "minecraft:block_state_property", "block", key,
                                "properties", Map.of("type", "double")))),
                Map.of("function", "minecraft:explosion_decay"))));
        var pool = new JsonObject();
        pool.addProperty("rolls", 1);
        pool.add("entries", GSON.toJsonTree(List.of(item)));
        if (!slab) pool.add("conditions", GSON.toJsonTree(List.of(Map.of("condition", "minecraft:survives_explosion"))));
        emit("data/" + MOD_ID + "/loot_table/blocks/" + id, Map.of("type", "minecraft:block", "pools", List.of(pool)));
    }

    private void model(String id, String parent, Map<String, String> textures) {
        emit(ASSETS + "models/block/" + id, Map.of("parent", "minecraft:block/" + parent, "textures", textures));
    }

    private void cube(String id) { model(id, "cube_all", Map.of("all", BLOCK + id)); }

    private void states(String id, Object variants) {
        emit(ASSETS + "blockstates/" + id, Map.of("variants", variants));
    }

    private static JsonObject variant(String model, int turns) {
        var result = new JsonObject();
        result.addProperty("model", BLOCK + model);
        int angle = Math.floorMod(turns, 4) * 90;
        if (angle != 0) result.addProperty("y", angle);
        return result;
    }

    private void tile(Block block, String id, JsonObject names) {
        String floor;
        if (id.startsWith("tiled_")) {
            String[] parts = id.split("_", 3);
            String colors = parts[2];
            for (var dye : net.minecraft.world.item.DyeColor.values()) {
                String first = dye.getName() + "_";
                if (colors.startsWith(first)) {
                    colors = dye.getName() + "_&_" + colors.substring(first.length());
                    break;
                }
            }
            names.addProperty(block.getDescriptionId(), "Tiled " + title(parts[1]) + " (" + title(colors) + ")");
            floor = "tiled_floor_" + parts[2];
        } else {
            floor = id.startsWith("limestone_brick_") ? "limestone_bricks" : id.substring(0, id.lastIndexOf('_'));
        }
        String texture = BLOCK + floor;
        var textures = Map.of("bottom", texture, "top", texture, "side", texture);
        if (block instanceof SlabBlock) {
            model(id, "slab", textures);
            model(id + "_top", "slab_top", textures);
            states(id, Map.of("type=bottom", variant(id, 0), "type=top", variant(id + "_top", 0),
                    "type=double", variant(floor, 0)));
        } else if (block instanceof StairBlock) {
            model(id, "stairs", textures);
            model(id + "_inner", "inner_stairs", textures);
            model(id + "_outer", "outer_stairs", textures);
            var variants = new JsonObject();
            for (String face : FACES) for (boolean top : BOTH) {
                for (String shape : List.of("straight", "inner_left", "inner_right", "outer_left", "outer_right")) {
                    // Stair templates face east. Flipping the half reverses the corner rotation.
                    int turns = FACES.indexOf(face) - 1;
                    if (!top && shape.endsWith("_left")) turns--;
                    if (top && shape.endsWith("_right")) turns++;
                    String suffix = shape.equals("straight") ? "" : "_" + shape.split("_")[0];
                    var v = variant(id + suffix, turns);
                    if (top) v.addProperty("x", 180);
                    if (top || v.has("y")) v.addProperty("uvlock", true);
                    variants.add("facing=" + face + ",half=" + (top ? "top" : "bottom") + ",shape=" + shape, v);
                }
            }
            states(id, variants);
        } else {
            cube(id);
            states(id, Map.of("", variant(id, 0)));
        }
    }

    private static String title(String value) {
        return java.util.Arrays.stream(value.split("_")).map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(java.util.stream.Collectors.joining(" "));
    }

    private void custom(String name, String id, List<JsonObject> elements) {
        emit(ASSETS + "models/block/" + name, Map.of("textures", Map.of("particle", BLOCK + id, "all", BLOCK + id),
                "elements", elements));
    }

    private JsonObject button(boolean pressed, String on, String off) {
        if (!pressed) return geometry.getAsJsonObject(off);
        var button = geometry.getAsJsonObject(on).deepCopy();
        button.addProperty("light_emission", 15);
        button.addProperty("shade_direction_override", "up");
        return button;
    }

    private void panel(String id) {
        var variants = new JsonObject();
        for (boolean lit : BOTH) for (boolean powered : BOTH) {
            String name = id + "_" + lit + "_" + powered;
            custom(name, id, List.of(geometry.getAsJsonObject("plate"),
                    button(powered, "green", "red"), button(lit, "lit", "white")));
            for (String face : FACES) variants.add("facing=" + face + ",lit=" + lit + ",powered=" + powered,
                    variant(name, FACES.indexOf(face)));
        }
        states(id, variants);
    }

    private void door(String id, boolean security) {
        var variants = new JsonObject();
        var sections = List.of("bottom", "middle", "top");
        if (security) custom(id + "_opened_empty", id, List.of());
        for (int part = 0; part < 3; part++) for (boolean open : BOTH) {
            for (boolean right : security ? List.of(false) : BOTH) {
                String template = id + "_" + (security ? (open ? "opened" : sections.get(part))
                        : sections.get(part) + (open ? "_open" : "_closed"));
                String name = template + (right ? "_right" : "");
                if (security && open && part < 2) name += "_empty";
                else {
                    var element = geometry.getAsJsonObject(security ? template : template.replace(id, "kitchen_door")).deepCopy();
                    if (right) for (String side : List.of("north", "south")) {
                        var uv = element.getAsJsonObject("faces").getAsJsonObject(side).getAsJsonArray("uv");
                        var u = uv.get(0);
                        uv.set(0, uv.get(2));
                        uv.set(2, u);
                    }
                    custom(name, id, List.of(element));
                }
                for (String face : FACES) {
                    int turns = FACES.indexOf(face) + (!security && open ? (right ? -1 : 1) : 0);
                    variants.add("facing=" + face + ",section=" + part + ",open=" + open
                            + (security ? "" : ",right=" + right), variant(name, turns));
                }
            }
        }
        states(id, variants);
    }
}
