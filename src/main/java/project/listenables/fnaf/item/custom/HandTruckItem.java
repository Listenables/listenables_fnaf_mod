package project.listenables.fnaf.item.custom;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import project.listenables.fnaf.entity.animatronic.AnimatronicEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HandTruckItem extends Item {
    private static final Map<UUID, UUID> SELECTED = new HashMap<>(); // player -> animatronic

    public HandTruckItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player,
                                                  LivingEntity target, InteractionHand hand) {
        if (!(target instanceof AnimatronicEntity)) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;

        if (!player.level().isBrightOutside()) {
            player.sendSystemMessage(Component.translatable("message.listenables_fnaf.hand_truck.night"));
            return InteractionResult.SUCCESS;
        }
        SELECTED.put(player.getUUID(), target.getUUID());
        player.sendSystemMessage(Component.translatable(
                "message.listenables_fnaf.stage.selected", target.getName()));
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        if (!level.isBrightOutside()) {
            player.sendSystemMessage(Component.translatable("message.listenables_fnaf.hand_truck.night"));
            return InteractionResult.CONSUME;
        }
        UUID id = SELECTED.get(player.getUUID());
        if (id == null) {
            player.sendSystemMessage(Component.translatable("message.listenables_fnaf.stage.select_first"));
            return InteractionResult.CONSUME;
        }
        if (!(((ServerLevel) level).getEntity(id) instanceof AnimatronicEntity animatronic)) {
            SELECTED.remove(player.getUUID()); // despawned or in another dimension
            player.sendSystemMessage(Component.translatable("message.listenables_fnaf.stage.select_first"));
            return InteractionResult.CONSUME;
        }

        animatronic.setStage(player.position(), level.dimension(), player.getYRot());
        SELECTED.remove(player.getUUID());
        player.sendSystemMessage(Component.translatable("message.listenables_fnaf.stage.set"));
        return InteractionResult.SUCCESS;
    }
}
