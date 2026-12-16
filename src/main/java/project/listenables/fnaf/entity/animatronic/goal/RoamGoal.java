package project.listenables.fnaf.entity.animatronic.goal;

import java.util.EnumSet;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import project.listenables.fnaf.entity.animatronic.AnimatronicEntity;

public class RoamGoal extends Goal {

    private final AnimatronicEntity animatronic;
    private final double speed;
    private Vec3 wantedPosition;

    public RoamGoal(AnimatronicEntity animatronic, double speed) {
        this.animatronic = animatronic;
        this.speed = speed;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!animatronic.isRoaming()) {
            return false;
        }

        Vec3 target = DefaultRandomPos.getPos(animatronic, 10, 7);
        if (target == null) {
            return false;
        }

        this.wantedPosition = target;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return animatronic.isRoaming() && !animatronic.getNavigation().isDone();
    }

    @Override
    public void start() {
        animatronic.getNavigation().moveTo(
                wantedPosition.x,
                wantedPosition.y,
                wantedPosition.z,
                speed
        );
    }

    @Override
    public void stop() {
        animatronic.getNavigation().stop();
        wantedPosition = null;
    }
}