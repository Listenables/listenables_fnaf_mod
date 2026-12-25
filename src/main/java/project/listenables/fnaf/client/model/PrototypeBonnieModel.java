// AI USED
package project.listenables.fnaf.client.model;

import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.entity.animatronic.PrototypeBonnieEntity;

public class PrototypeBonnieModel extends GeoModel<PrototypeBonnieEntity> {

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id("entity/" + PrototypeBonnieEntity.RESOURCE);
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id(
                "textures/entity/" + PrototypeBonnieEntity.RESOURCE + ".png"
        );
    }

    @Override
    public Identifier getAnimationResource(PrototypeBonnieEntity animatable) {
        return ListenableSFiveNightsAtFreddyS.id("entity/" + PrototypeBonnieEntity.RESOURCE);
    }
}
