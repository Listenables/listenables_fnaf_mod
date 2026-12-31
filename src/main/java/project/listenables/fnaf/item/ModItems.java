package project.listenables.fnaf.item;

import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.ItemLore;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.entity.ModEntities;
import project.listenables.fnaf.item.custom.HandTruckItem;

public class ModItems {

    public static final Item HAND_TRUCK = registerItem("hand_truck", HandTruckItem::new);

    public static final List<Item> SLICES = List.of(
            registerItem("slice_of_cheese_pizza", p -> new Item(p.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).build()))),
            registerItem("slice_of_pepperoni_pizza", p -> new Item(p.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).build()))),
            registerItem("slice_of_extra_pepperoni_pizza", p -> new Item(p.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).build()))),
            registerItem("slice_of_3meats_pizza", p -> new Item(p.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).build()))));

    // This order matches Power.Mode and the sneak-use cycle.
    public static final List<Item> CONNECTORS = List.of(
            registerItem("breaker_connector", Item::new),
            registerItem("breaker_connector_day", Item::new),
            registerItem("breaker_connector_night", Item::new),
            registerItem("breaker_connector_tripped", Item::new),
            registerItem("button_connector", Item::new));

    public static final List<Item> POSTERS = List.of(
            registerItem("celebrate_poster", p -> new PosterItem(p, "celebrate_poster")),
            registerItem("employee_poster", p -> new PosterItem(p, "employee_poster")),
            registerItem("caution_poster", p -> new PosterItem(p, "caution_poster")));

    public static final List<Item> EXTRA = java.util.stream.Stream.of(SLICES, CONNECTORS, POSTERS)
            .flatMap(List::stream).toList();

    private static Item.Properties withLore(String name, Item.Properties properties) {
        if (!name.equals("hand_truck")) return properties;
        String prefix = "item.listenables_fnaf." + name + ".lore.";
        return properties.component(DataComponents.LORE,
                new ItemLore(List.of(
                        Component.translatable(prefix + 1),
                        Component.translatable(prefix + 2),
                        Component.translatable(prefix + 3))));
    }

    private static Item registerItem(String name, Function<Item.Properties, Item> function) {
        return Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(ListenableSFiveNightsAtFreddyS.MOD_ID, name),
                function.apply(withLore(name, new Item.Properties()).setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ListenableSFiveNightsAtFreddyS.MOD_ID, name)))));
    }

    public static final Item BONNIETHERABBIT_SPAWNEGG =
            registerItem("bonnie_the_rabbit_spawn_egg",
                    properties -> new SpawnEggItem(
                            properties.spawnEgg(ModEntities.BONNIETHERABBIT)
                    ));
    public static final Item PROTOTYPEBONNIE_SPAWNEGG =
            registerItem("prototype_bonnie_spawn_egg",
                    properties -> new SpawnEggItem(
                            properties.spawnEgg(ModEntities.PROTOTYPEBONNIE)
                    ));
    public static final Item WITHEREDBONNIE_SPAWNEGG =
            registerItem("withered_bonnie_spawn_egg",
                    properties -> new SpawnEggItem(
                            properties.spawnEgg(ModEntities.WITHEREDBONNIE)
                    ));
    public static final Item WITHEREDFREDDY_SPAWNEGG =
            registerItem("withered_freddy_spawn_egg",
                    properties -> new SpawnEggItem(
                            properties.spawnEgg(ModEntities.WITHEREDFREDDY)
                    ));
    public static final Item CHICATHECHICKEN_SPAWNEGG =
            registerItem("chica_the_chicken_spawn_egg",
                    properties -> new SpawnEggItem(
                            properties.spawnEgg(ModEntities.CHICATHECHICKEN)
                    ));
    public static final Item FOXYTHEPIRATE_SPAWNEGG =
            registerItem("foxy_the_pirate_spawn_egg",
                    properties -> new SpawnEggItem(
                            properties.spawnEgg(ModEntities.FOXYTHEPIRATE)
                    ));
    public static final Item FREDDYFAZBEAR_SPAWNEGG =
            registerItem("freddy_fazbear_spawn_egg",
                    properties -> new SpawnEggItem(
                            properties.spawnEgg(ModEntities.FREDDYFAZBEAR)
                    ));
    public static final Item GOLDENFREDDY_SPAWNEGG =
            registerItem("golden_freddy_spawn_egg",
                    properties -> new SpawnEggItem(
                            properties.spawnEgg(ModEntities.GOLDENFREDDY)
                    ));

    public  static void registerModItems() {
        ListenableSFiveNightsAtFreddyS.LOGGER.info("Registering Mod Items for: "+ ListenableSFiveNightsAtFreddyS.MOD_ID);
    }
}
