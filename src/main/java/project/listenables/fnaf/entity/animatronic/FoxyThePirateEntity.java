package project.listenables.fnaf.entity.animatronic;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import project.listenables.fnaf.sound.ModSounds;

import java.util.List;

public class FoxyThePirateEntity extends AnimatronicEntity {

    public FoxyThePirateEntity(EntityType<? extends FoxyThePirateEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected String animationName() {
        return "foxy_the_pirate";
    }

    @Override
    protected SoundEvent getAnimatronicHurtSound() { return ModSounds.HURT; }

    @Override
    protected double getChaseSpeedMultiplier() { return 1.6; }

    @Override
    protected boolean hasChaseAnimation() { return true; }

    @Override
    protected SoundEvent getChaseSound() { return ModSounds.FOXY_RUN; }

    @Override
    protected int getChaseSoundInterval() { return project.listenables.fnaf.WorldSettings.NumberRule.FOXY_COOLDOWN.get(level()) * 20; }

    @Override
    protected SoundEvent getAnimatronicDeathSound() { return ModSounds.DEATH; }

    @Override
    protected SoundEvent getAnimatronicStepSound() { return ModSounds.STEP; }

    private static final List<WeightedSound> NIGHT_SOUNDS = List.of(
            WeightedSound.of(ModSounds.FOXY_HUM, 4),
            WeightedSound.silence(16)                    // 3 out of 12 rolls play nothing
    );

    @Override
    protected List<WeightedSound> getNightIdleSounds() {
        return NIGHT_SOUNDS;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAnimatronicAttributes()
                .add(Attributes.ATTACK_DAMAGE, 10.0);
    }
}