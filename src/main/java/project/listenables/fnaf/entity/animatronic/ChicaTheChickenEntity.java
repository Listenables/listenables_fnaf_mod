package project.listenables.fnaf.entity.animatronic;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import project.listenables.fnaf.sound.ModSounds;

import java.util.List;

public class ChicaTheChickenEntity extends AnimatronicEntity {

    public ChicaTheChickenEntity(EntityType<? extends ChicaTheChickenEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected String animationName() {
        return "chica_the_chicken";
    }

    @Override
    protected SoundEvent getAnimatronicHurtSound() { return ModSounds.HURT; }

    @Override
    protected SoundEvent getAnimatronicDeathSound() { return ModSounds.DEATH; }

    @Override
    protected SoundEvent getAnimatronicStepSound() { return ModSounds.STEP; }

    private static final List<WeightedSound> NIGHT_SOUNDS = List.of(
            WeightedSound.of(ModSounds.GROAN, 4),
            WeightedSound.silence(12)                    // 3 out of 12 rolls play nothing
    );

    @Override
    protected List<WeightedSound> getNightIdleSounds() {
        return NIGHT_SOUNDS;
    }

    // Use the shared defaults, or tweak per animatronic, e.g.
    // createAnimatronicAttributes().add(Attributes.MOVEMENT_SPEED, 0.25)
    public static AttributeSupplier.Builder createAttributes() {
        return createAnimatronicAttributes();
    }
}