// AI USED
package project.listenables.fnaf.client.model;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.entity.animatronic.BonnieTheRabbitEntity;
import project.listenables.fnaf.entity.animatronic.ChicaTheChickenEntity;

public class ChicaTheChickenModel extends GeoModel<ChicaTheChickenEntity> {

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id("entity/chica_the_chicken");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id(
                "textures/entity/chica_the_chicken.png"
        );
    }

    @Override
    public Identifier getAnimationResource(ChicaTheChickenEntity animatable) {
        return ListenableSFiveNightsAtFreddyS.id("entity/chica_the_chicken");
    }
}