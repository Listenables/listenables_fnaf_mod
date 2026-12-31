package project.listenables.fnaf.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;

@Mixin(Painting.class)
abstract class PosterDropMixin {
    @ModifyExpressionValue(method={"dropItem","getPickResult"}, at=@At(value="FIELD",
            target="Lnet/minecraft/world/item/Items;PAINTING:Lnet/minecraft/world/item/Item;"))
    private Item lfnaf$poster(Item original) {
        var variant=((Painting)(Object)this).getVariant().unwrapKey();
        if (variant.isEmpty()) return original;
        var id=variant.get().identifier();
        if (!id.getNamespace().equals(ListenableSFiveNightsAtFreddyS.MOD_ID) || !id.getPath().endsWith("_poster")) return original;
        return BuiltInRegistries.ITEM.getOptional(id).orElse(original);
    }
}
