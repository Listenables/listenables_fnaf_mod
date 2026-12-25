package project.listenables.fnaf.client.model;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.entity.animatronic.WitheredFreddyEntity;

public class WitheredFreddyModel extends GeoModel<WitheredFreddyEntity> {

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id("entity/withered_freddy");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id("textures/entity/withered_freddy.png");
    }

    @Override
    public Identifier getAnimationResource(WitheredFreddyEntity animatable) {
        return ListenableSFiveNightsAtFreddyS.id("entity/freddy_fazbear");
    }
}