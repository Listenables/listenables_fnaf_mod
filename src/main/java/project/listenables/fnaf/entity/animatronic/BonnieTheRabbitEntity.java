package project.listenables.fnaf.entity.animatronic;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import project.listenables.fnaf.sound.ModSounds;

import java.util.List;

public class BonnieTheRabbitEntity extends AnimatronicEntity {

    public BonnieTheRabbitEntity(EntityType<? extends BonnieTheRabbitEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected String animationName() {
        return "bonnie_the_rabbit";
    }

    @Override
    protected SoundEvent getAnimatronicHurtSound() { return ModSounds.HURT; }

    @Override
    protected SoundEvent getAnimatronicDeathSound() { return ModSounds.DEATH; }

    @Override
    protected SoundEvent getAnimatronicStepSound() { return ModSounds.STEP; }

    private static final List<WeightedSound> NIGHT_SOUNDS = List.of(
            WeightedSound.of(ModSounds.GROAN, 2),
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