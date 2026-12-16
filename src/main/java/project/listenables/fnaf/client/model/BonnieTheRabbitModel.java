// AI USED
package project.listenables.fnaf.client.model;

import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.entity.animatronic.BonnieTheRabbitEntity;

public class BonnieTheRabbitModel extends GeoModel<BonnieTheRabbitEntity> {

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id("entity/bonnie_the_rabbit");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id(
                "textures/entity/bonnie_the_rabbit.png"
        );
    }

    @Override
    public Identifier getAnimationResource(BonnieTheRabbitEntity animatable) {
        return ListenableSFiveNightsAtFreddyS.id("entity/bonnie_the_rabbit");
    }
}