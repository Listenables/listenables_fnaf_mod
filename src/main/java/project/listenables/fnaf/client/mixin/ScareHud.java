package project.listenables.fnaf.client.mixin;

import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import project.listenables.fnaf.client.ScareView;

@Mixin(Gui.class)
abstract class ScareHud {
    @Inject(method="extractRenderState",at=@At("HEAD"),cancellable=true)
    private void lfnaf$hideHud(CallbackInfo ci) {
        if (ScareView.actor!=null) ci.cancel();
    }
}
