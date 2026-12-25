package project.listenables.fnaf.entity.animatronic;

import java.util.List;
import net.minecraft.sounds.SoundEvent;
import project.listenables.fnaf.sound.ModSounds;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

public class WitheredBonnieEntity extends BonnieTheRabbitEntity {
    @Override
    protected SoundEvent getAnimatronicDeathSound() { return ModSounds.WITHERED_DEATH; }

    public static final String RESOURCE = exportedVariant("withered_bonnie");

    public static AttributeSupplier.Builder createAttributes() {
        return createAnimatronicAttributes().add(Attributes.MOVEMENT_SPEED, 0.14);
    }

    public WitheredBonnieEntity(EntityType<? extends WitheredBonnieEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected String animationName() { return RESOURCE; }

    @Override
    protected List<WeightedSound> getNightIdleSounds() { return List.of(); }
}
