package project.listenables.fnaf.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PostSpawnProcessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import project.listenables.fnaf.entity.animatronic.AnimatronicEntity;

@Mixin(EntityType.class)
abstract class SpawnEggFacingMixin {
    @Inject(method = "createDefaultStackConfig", at = @At("RETURN"), cancellable = true)
    private static <T extends Entity> void faceEggUser(Level level, ItemStack stack, LivingEntity user,
            CallbackInfoReturnable<PostSpawnProcessor<T>> result) {
        if (user instanceof Player player && stack.getItem() instanceof SpawnEggItem) {
            result.setReturnValue(result.getReturnValue().andThen(entity -> {
                if (entity instanceof AnimatronicEntity animatronic) animatronic.faceEggUser(player);
            }));
        }
    }
}
