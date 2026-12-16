package project.listenables.fnaf.entity.animatronic;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import project.listenables.fnaf.sound.ModSounds;

import java.util.List;

public class FreddyFazbearEntity extends AnimatronicEntity {

    public FreddyFazbearEntity(EntityType<? extends FreddyFazbearEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected String animationName() {
        return "freddy_fazbear";
    }

    @Override
    protected SoundEvent getAnimatronicHurtSound() { return ModSounds.HURT; }

    @Override
    protected SoundEvent getAnimatronicDeathSound() { return ModSounds.DEATH; }

    @Override
    protected SoundEvent getAnimatronicStepSound() { return ModSounds.STEP; }

    private static final List<WeightedSound> NIGHT_SOUNDS = List.of(
            WeightedSound.of(ModSounds.LAUGH, 3),
            WeightedSound.silence(12)                    // 3 out of 12 rolls play nothing
    );

    @Override
    protected List<WeightedSound> getNightIdleSounds() {
        return NIGHT_SOUNDS;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAnimatronicAttributes();
    }
}