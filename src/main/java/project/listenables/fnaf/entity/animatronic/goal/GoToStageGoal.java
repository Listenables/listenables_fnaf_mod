// AI USED
package project.listenables.fnaf.entity.animatronic.goal;

import java.util.EnumSet;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import project.listenables.fnaf.entity.animatronic.AnimatronicEntity;
import project.listenables.fnaf.entity.animatronic.AnimatronicState;

public class GoToStageGoal extends Goal {

    private static final int REPATH_INTERVAL = 20; // ticks

    private final AnimatronicEntity animatronic;
    private int repathDelay;

    public GoToStageGoal(AnimatronicEntity animatronic) {
        this.animatronic = animatronic;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return canNavigateToStage();
    }

    @Override
    public boolean canContinueToUse() {
        return canNavigateToStage();
    }

    @Override
    public void start() {
        repathDelay = 0;
    }

    @Override
    public void tick() {
        if (repathDelay-- > 0) {
            return;
        }
        repathDelay = REPATH_INTERVAL;

        Vec3 stage = animatronic.getStagePosition();
        if (stage == null) {
            return;
        }

        animatronic.getNavigation().moveTo(stage.x, stage.y, stage.z, 1.0);
    }

    @Override
    public void stop() {
        animatronic.getNavigation().stop();
    }

    private boolean canNavigateToStage() {
        if (animatronic.getAnimatronicState() != AnimatronicState.TO_STAGE) {
            return false;
        }

        Vec3 stage = animatronic.getStagePosition();
        if (stage == null || animatronic.getStageDimension() == null) {
            return false;
        }

        if (!animatronic.level().dimension().equals(animatronic.getStageDimension())) {
            return false;
        }

        return animatronic.distanceToSqr(stage)
                > AnimatronicEntity.ARRIVE_DISTANCE * AnimatronicEntity.ARRIVE_DISTANCE;
    }
}