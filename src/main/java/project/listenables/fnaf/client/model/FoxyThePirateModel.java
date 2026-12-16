package project.listenables.fnaf.client.model;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.entity.animatronic.FoxyThePirateEntity;

public class FoxyThePirateModel extends GeoModel<FoxyThePirateEntity> {

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id("entity/foxy_the_pirate");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return ListenableSFiveNightsAtFreddyS.id("textures/entity/foxy_the_pirate.png");
    }

    @Override
    public Identifier getAnimationResource(FoxyThePirateEntity animatable) {
        return ListenableSFiveNightsAtFreddyS.id("entity/foxy_the_pirate");
    }
}