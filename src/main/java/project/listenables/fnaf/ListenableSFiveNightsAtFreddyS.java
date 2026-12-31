package project.listenables.fnaf;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import project.listenables.fnaf.block.ModBlocks;
import project.listenables.fnaf.entity.ModEntities;
import project.listenables.fnaf.entity.animatronic.AnimatronicEntity;
import project.listenables.fnaf.item.ModItems;
import project.listenables.fnaf.item.custom.HandTruckItem;
import project.listenables.fnaf.sound.ModSounds;
import project.listenables.fnaf.tabs.ModCreativeModeTabs;

public class ListenableSFiveNightsAtFreddyS implements ModInitializer {
	public static final String MOD_ID = "listenables_fnaf";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		ModBlocks.initialize();
        HandTruckItem.registerCommand();
        WorldSettings.initialize();
        Scares.initialize();
		ModCreativeModeTabs.registerModCreativeModeTabs();

		ModEntities.initialize();
		ModItems.registerModItems();
		ModSounds.init();

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (level.isClientSide() || !(entity instanceof AnimatronicEntity)) {
				return InteractionResult.PASS;
			}
			if (!player.getItemInHand(hand).is(ModItems.HAND_TRUCK)) {
				return InteractionResult.PASS;
			}

			if (!WorldSettings.allowTruck(level)) {
                player.sendSystemMessage(Component.translatable("message.listenables_fnaf.hand_truck.night"));
                return InteractionResult.FAIL;
            }
            Identifier typeId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
			Item egg = BuiltInRegistries.ITEM.getValue(
					Identifier.fromNamespaceAndPath(typeId.getNamespace(), typeId.getPath() + "_spawn_egg"));

			entity.spawnAtLocation((ServerLevel) level, new ItemStack(egg));
			player.sendSystemMessage(Component.translatable("message.listenables_fnaf.pack.success", entity.getName()));
			entity.discard();
			return InteractionResult.SUCCESS;
		});
		LOGGER.info("Hello Fabric world!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
