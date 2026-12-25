package project.listenables.fnaf.entity.animatronic;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import project.listenables.fnaf.sound.ModSounds;

import java.util.List;

public class GoldenFreddyEntity extends AnimatronicEntity {

    public GoldenFreddyEntity(EntityType<? extends GoldenFreddyEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected String animationName() {
        return "golden_freddy";
    }

    @Override
    public boolean isStaticProp() { return true; }

    @Override
    public boolean hasStageAnimation() { return false; }

    @Override
    protected SoundEvent getAnimatronicHurtSound() { return ModSounds.HURT; }

    @Override
    protected SoundEvent getAnimatronicDeathSound() { return ModSounds.GF_JUMPSCARE; }

    @Override
    protected SoundEvent getAnimatronicStepSound() { return ModSounds.STEP; }

    private static final List<WeightedSound> NIGHT_SOUNDS = List.of(
            WeightedSound.of(ModSounds.GF_LAUGH, 2),
            WeightedSound.of(ModSounds.GF_VOICES, 2),
            WeightedSound.silence(17)                    // 3 out of 12 rolls play nothing
    );

    @Override
    protected List<WeightedSound> getNightIdleSounds() {
        return NIGHT_SOUNDS;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAnimatronicAttributes();
    }
}
