package project.listenables.fnaf.tabs;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.block.ModBlocks;
import project.listenables.fnaf.item.ModItems;

public class ModCreativeModeTabs {

    public static final CreativeModeTab FNAF_ITEMS = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(ListenableSFiveNightsAtFreddyS.MOD_ID, "fnaf_items"),
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.HAND_TRUCK))
                    .title(Component.translatable("tab.listenables_fnaf.fnaf_items"))
                    .displayItems((parameters, output) -> { output.accept(ModItems.HAND_TRUCK); ModItems.EXTRA.forEach(output::accept); })
                    .build());

    public static final CreativeModeTab FNAF_BLOCKS = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            ListenableSFiveNightsAtFreddyS.id("fnaf_blocks"),
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModBlocks.CHECKERED_WALL_LIGHT_GRAY))
                    .title(Component.translatable("tab.listenables_fnaf.fnaf_blocks"))
                    .displayItems((parameters, output) -> ModBlocks.ALL.forEach(output::accept))
                    .build());

    public static final CreativeModeTab FNAF_ANIMATRONICS = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(ListenableSFiveNightsAtFreddyS.MOD_ID, "fnaf_animatronics"),
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.FREDDYFAZBEAR_SPAWNEGG))
                    .title(Component.translatable("tab.listenables_fnaf.fnaf_animatronics"))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.BONNIETHERABBIT_SPAWNEGG);
                        output.accept(ModItems.PROTOTYPEBONNIE_SPAWNEGG);
                        output.accept(ModItems.WITHEREDBONNIE_SPAWNEGG);
                        output.accept(ModItems.CHICATHECHICKEN_SPAWNEGG);
                        output.accept(ModItems.FOXYTHEPIRATE_SPAWNEGG);
                        output.accept(ModItems.FREDDYFAZBEAR_SPAWNEGG);
                        output.accept(ModItems.WITHEREDFREDDY_SPAWNEGG);
                        output.accept(ModItems.GOLDENFREDDY_SPAWNEGG);
                    })

                    .build());

    public static void registerModCreativeModeTabs() {
        ListenableSFiveNightsAtFreddyS.LOGGER.info("Registering Creative Mode Tabs" + ListenableSFiveNightsAtFreddyS.MOD_ID);
    }
}
