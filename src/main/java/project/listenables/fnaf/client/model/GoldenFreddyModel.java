package project.listenables.fnaf.client.model;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.entity.animatronic.GoldenFreddyEntity;

public class GoldenFreddyModel extends GeoModel<GoldenFreddyEntity> {

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id("entity/golden_freddy");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id("textures/entity/golden_freddy.png");
    }

    @Override
    public Identifier getAnimationResource(GoldenFreddyEntity animatable) {
        return ListenableSFiveNightsAtFreddyS.id("entity/golden_freddy");
    }
}