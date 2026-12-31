package project.listenables.fnaf.client.mixin;

import net.minecraft.client.*;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import project.listenables.fnaf.entity.animatronic.AnimatronicEntity;

@Mixin(Camera.class)
abstract class ScareCamera {
    @Shadow protected abstract void setRotation(float yaw, float pitch);
    @Shadow protected abstract void setPosition(Vec3 pos);
    @Unique private int lfnaf$start;
    @Unique private AnimatronicEntity lfnaf$actor;

    @Inject(method="update",at=@At(value="INVOKE",target="Lnet/minecraft/client/Camera;alignWithEntity(F)V",shift=At.Shift.AFTER))
    private void lfnaf$camera(DeltaTracker delta, CallbackInfo info) {
        var actor=project.listenables.fnaf.client.ScareView.actor;
        if (actor==null) { lfnaf$actor=null; return; }
        if (lfnaf$actor!=actor) {
            lfnaf$actor=actor;
            lfnaf$start=actor.tickCount;
        }
        boolean freddy=actor.getType()==project.listenables.fnaf.entity.ModEntities.FREDDYFAZBEAR;
        double zoom=Math.max(0,1-(actor.tickCount-lfnaf$start)/6.0);
        double distance=freddy?.87+.68*zoom*zoom:1.85;
        float yaw=actor.yBodyRot;
        setPosition(actor.position().add(0,freddy?2.54:2.32,0).add(Vec3.directionFromRotation(0,yaw).scale(distance)));
        setRotation(yaw+180,freddy?-2:-5);
    }
}
