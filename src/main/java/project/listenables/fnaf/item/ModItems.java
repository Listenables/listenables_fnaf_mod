package project.listenables.fnaf.item;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.world.item.CreativeModeTabs;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import project.listenables.fnaf.entity.ModEntities;
import project.listenables.fnaf.item.custom.HandTruckItem;

import java.util.function.Function;

public class ModItems {

    public static final Item HAND_TRUCK = registerItem("hand_truck", HandTruckItem::new);

    private static Item registerItem(String name, Function<Item.Properties, Item> function) {
        return Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(ListenableSFiveNightsAtFreddyS.MOD_ID, name),
                function.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ListenableSFiveNightsAtFreddyS.MOD_ID, name)))));
    }

    public static final Item BONNIETHERABBIT_SPAWNEGG =
            registerItem("bonnie_the_rabbit_spawn_egg",
                    properties -> new SpawnEggItem(
                            properties.spawnEgg(ModEntities.BONNIETHERABBIT)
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

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> {
            output.accept(HAND_TRUCK);
        });
    }
}
