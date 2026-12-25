//AI USED
package project.listenables.fnaf.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.entity.animatronic.BonnieTheRabbitEntity;
import project.listenables.fnaf.entity.animatronic.ChicaTheChickenEntity;
import project.listenables.fnaf.entity.animatronic.FoxyThePirateEntity;
import project.listenables.fnaf.entity.animatronic.FreddyFazbearEntity;
import project.listenables.fnaf.entity.animatronic.GoldenFreddyEntity;
import project.listenables.fnaf.entity.animatronic.PrototypeBonnieEntity;
import project.listenables.fnaf.entity.animatronic.WitheredBonnieEntity;
import project.listenables.fnaf.entity.animatronic.WitheredFreddyEntity;

public class ModEntities {

    public static final EntityType<BonnieTheRabbitEntity> BONNIETHERABBIT = register(
            createKey("bonnie_the_rabbit"),
            EntityType.Builder.<BonnieTheRabbitEntity>of(BonnieTheRabbitEntity::new, MobCategory.CREATURE)
                    .sized(0.8f, 2.9f),
            BonnieTheRabbitEntity.createAttributes()
    );
    public static final EntityType<PrototypeBonnieEntity> PROTOTYPEBONNIE = register(
            createKey("prototype_bonnie"),
            EntityType.Builder.<PrototypeBonnieEntity>of(PrototypeBonnieEntity::new, MobCategory.CREATURE)
                    .sized(0.8f, 2.9f),
            PrototypeBonnieEntity.createAttributes()
    );
    public static final EntityType<WitheredBonnieEntity> WITHEREDBONNIE = register(
            createKey("withered_bonnie"),
            EntityType.Builder.<WitheredBonnieEntity>of(WitheredBonnieEntity::new, MobCategory.CREATURE)
                    .sized(0.8f, 2.9f),
            WitheredBonnieEntity.createAttributes()
    );
    public static final EntityType<WitheredFreddyEntity> WITHEREDFREDDY = register(
            createKey("withered_freddy"),
            EntityType.Builder.<WitheredFreddyEntity>of(WitheredFreddyEntity::new, MobCategory.CREATURE)
                    .sized(0.8f, 2.9f),
            WitheredFreddyEntity.createAttributes()
    );
    public static final EntityType<ChicaTheChickenEntity> CHICATHECHICKEN = register(
            createKey("chica_the_chicken"),
            EntityType.Builder.<ChicaTheChickenEntity>of(ChicaTheChickenEntity::new, MobCategory.CREATURE)
                    .sized(0.8f, 2.9f),
            ChicaTheChickenEntity.createAttributes()
    );
    public static final EntityType<FoxyThePirateEntity> FOXYTHEPIRATE = register(
            createKey("foxy_the_pirate"),
            EntityType.Builder.<FoxyThePirateEntity>of(FoxyThePirateEntity::new, MobCategory.CREATURE)
                    .sized(0.8f, 2.9f),
            FoxyThePirateEntity.createAttributes()
    );
    public static final EntityType<FreddyFazbearEntity> FREDDYFAZBEAR = register(
            createKey("freddy_fazbear"),
            EntityType.Builder.<FreddyFazbearEntity>of(FreddyFazbearEntity::new, MobCategory.CREATURE)
                    .sized(0.8f, 2.9f),
            FreddyFazbearEntity.createAttributes()
    );
    public static final EntityType<GoldenFreddyEntity> GOLDENFREDDY = register(
            createKey("golden_freddy"),
            EntityType.Builder.<GoldenFreddyEntity>of(GoldenFreddyEntity::new, MobCategory.CREATURE)
                    .sized(0.8f, 2.9f),
            GoldenFreddyEntity.createAttributes()
    );

    private static ResourceKey<EntityType<?>> createKey(String name) {
        return ResourceKey.create(
                Registries.ENTITY_TYPE,
                ListenableSFiveNightsAtFreddyS.id(name)
        );
    }

    private static <T extends Entity> EntityType<T> register(
            ResourceKey<EntityType<?>> key,
            EntityType.Builder<T> builder
    ) {
        return Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                key,
                builder.build(key)
        );
    }

    private static <T extends LivingEntity> EntityType<T> register(
            ResourceKey<EntityType<?>> key,
            EntityType.Builder<T> builder,
            AttributeSupplier.Builder attributes
    ) {
        EntityType<T> type = register(key, builder);
        FabricDefaultAttributeRegistry.register(type, attributes);
        return type;
    }

    public static void initialize() {
        ListenableSFiveNightsAtFreddyS.LOGGER.info("Registering Mod Entities for: "+ ListenableSFiveNightsAtFreddyS.MOD_ID);
    }
}
