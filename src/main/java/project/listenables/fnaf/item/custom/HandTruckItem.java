package project.listenables.fnaf.item.custom;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import project.listenables.fnaf.WorldSettings;
import project.listenables.fnaf.entity.animatronic.AnimatronicEntity;

public class HandTruckItem extends Item {
    private static final Map<UUID, UUID> SELECTED = new HashMap<>(); // player -> animatronic

    public static void registerCommand() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) ->
                dispatcher.register(Commands.literal("fnaf_set_stage")
                        .executes(ctx -> moveNearest(ctx.getSource().getPlayerOrException(), ""))
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(ctx -> moveNearest(ctx.getSource().getPlayerOrException(),
                                        StringArgumentType.getString(ctx, "name"))))));
    }

    public static int moveNearest(ServerPlayer player, String name) {
        if (!player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)
                && !player.entityTags().contains("fnaf_admin")) return 0;
        AnimatronicEntity nearest = null;
        for (var entity : player.level().getAllEntities()) {
            if (!(entity instanceof AnimatronicEntity candidate) || !candidate.isAlive()) continue;
            if (!name.isEmpty() && !BuiltInRegistries.ENTITY_TYPE
                    .getKey(candidate.getType()).getPath().equals(name)) continue;
            if (nearest == null || player.distanceToSqr(candidate) < player.distanceToSqr(nearest)) nearest = candidate;
        }
        if (nearest == null) {
            player.sendSystemMessage(Component.translatable("message.listenables_fnaf.stage.not_found"));
            return 0;
        }
        if (!nearest.relocateStage(player)) {
            player.sendSystemMessage(Component.translatable("message.listenables_fnaf.stage.no_floor"));
            return 0;
        }
        player.sendSystemMessage(Component.translatable("message.listenables_fnaf.stage.set"));
        return 1;
    }

    public HandTruckItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player,
                                                  LivingEntity target, InteractionHand hand) {
        if (!(target instanceof AnimatronicEntity animatronic)) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;

        if (!WorldSettings.allowTruck(player.level())) {
            player.sendSystemMessage(Component.translatable("message.listenables_fnaf.hand_truck.night"));
            return InteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            if (!animatronic.hasStageAnimation()) {
                player.sendSystemMessage(Component.translatable(
                        "message.listenables_fnaf.stage.static_only", target.getName()));
            } else {
                animatronic.toggleStagePose();
                player.sendSystemMessage(Component.translatable(animatronic.isStaticStage()
                        ? "message.listenables_fnaf.stage.static"
                        : "message.listenables_fnaf.stage.animated", target.getName()));
            }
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

        if (!WorldSettings.allowTruck(level)) {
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

        if (player.isShiftKeyDown() && animatronic.getType()==project.listenables.fnaf.entity.ModEntities.FREDDYFAZBEAR) {
            animatronic.blackoutSpot=player.blockPosition();
            SELECTED.remove(player.getUUID());
            player.sendSystemMessage(Component.literal("Blackout position set"));
            return InteractionResult.SUCCESS;
        }
        if (!animatronic.relocateStage(player)) {
            player.sendSystemMessage(Component.translatable("message.listenables_fnaf.stage.no_floor"));
            return InteractionResult.CONSUME;
        }
        SELECTED.remove(player.getUUID());
        player.sendSystemMessage(Component.translatable("message.listenables_fnaf.stage.set"));
        return InteractionResult.SUCCESS;
    }
}
