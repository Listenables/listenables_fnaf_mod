package project.listenables.fnaf.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.item.HangingEntityItem;
import net.minecraft.world.item.context.UseOnContext;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;

final class PosterItem extends HangingEntityItem {
    private final ResourceKey<PaintingVariant> key;
    PosterItem(Properties properties, String name) {
        super(EntityTypes.PAINTING, properties);
        key = ResourceKey.create(Registries.PAINTING_VARIANT, ListenableSFiveNightsAtFreddyS.id(name));
    }

    @Override public InteractionResult useOn(UseOnContext ctx) {
        var stack = ctx.getItemInHand();
        var previous = stack.set(DataComponents.PAINTING_VARIANT, ctx.getLevel().registryAccess().getOrThrow(key));
        try {
            return super.useOn(ctx);
        } finally {
            stack.set(DataComponents.PAINTING_VARIANT, previous);
        }
    }
}
