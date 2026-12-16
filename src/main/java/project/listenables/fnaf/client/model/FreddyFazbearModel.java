package project.listenables.fnaf.client.model;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.entity.animatronic.FreddyFazbearEntity;

public class FreddyFazbearModel extends GeoModel<FreddyFazbearEntity> {

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id("entity/freddy_fazbear");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id("textures/entity/freddy_fazbear.png");
    }

    @Override
    public Identifier getAnimationResource(FreddyFazbearEntity animatable) {
        return ListenableSFiveNightsAtFreddyS.id("entity/freddy_fazbear");
    }
}