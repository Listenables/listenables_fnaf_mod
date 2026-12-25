// AI USED
package project.listenables.fnaf.client.model;

import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.entity.animatronic.WitheredBonnieEntity;

public class WitheredBonnieModel extends GeoModel<WitheredBonnieEntity> {

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id("entity/" + WitheredBonnieEntity.RESOURCE);
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id(
                "textures/entity/" + WitheredBonnieEntity.RESOURCE + ".png"
        );
    }

    @Override
    public Identifier getAnimationResource(WitheredBonnieEntity animatable) {
        return ListenableSFiveNightsAtFreddyS.id("entity/" + WitheredBonnieEntity.RESOURCE);
    }
}
