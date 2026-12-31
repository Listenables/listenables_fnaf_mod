package project.listenables.fnaf.client.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import project.listenables.fnaf.client.ScareView;

@Mixin(GameRenderer.class)
abstract class ScareHand {
    @Inject(method="renderItemInHand",at=@At("HEAD"),cancellable=true)
    private void lfnaf$hideItem(CallbackInfo ci) {
        if (ScareView.actor!=null) ci.cancel();
    }
}
