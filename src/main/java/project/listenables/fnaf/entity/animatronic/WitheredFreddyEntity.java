package project.listenables.fnaf.entity.animatronic;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import project.listenables.fnaf.sound.ModSounds;

// The Withered Freddy rig shares Freddy's animation IDs and nighttime laugh.
public class WitheredFreddyEntity extends FreddyFazbearEntity {
    public WitheredFreddyEntity(EntityType<? extends WitheredFreddyEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected SoundEvent getAnimatronicDeathSound() {
        return ModSounds.WITHERED_DEATH;
    }
}
