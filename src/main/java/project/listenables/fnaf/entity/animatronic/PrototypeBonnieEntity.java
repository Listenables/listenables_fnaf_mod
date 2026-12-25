package project.listenables.fnaf.entity.animatronic;

import java.util.List;
import net.minecraft.sounds.SoundEvent;
import project.listenables.fnaf.sound.ModSounds;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class PrototypeBonnieEntity extends BonnieTheRabbitEntity {
    @Override
    protected SoundEvent getAnimatronicDeathSound() { return ModSounds.PROTOTYPE_DEATH; }

    public static final String RESOURCE = exportedVariant("prototype_bonnie");

    public PrototypeBonnieEntity(EntityType<? extends PrototypeBonnieEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected String animationName() { return RESOURCE; }

    @Override
    public boolean isStaticProp() { return true; }

    @Override
    protected List<WeightedSound> getNightIdleSounds() { return List.of(); }
}
