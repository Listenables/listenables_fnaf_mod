package project.listenables.fnaf.client.renderer;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import project.listenables.fnaf.client.model.FoxyThePirateModel;
import project.listenables.fnaf.entity.animatronic.FoxyThePirateEntity;

public class FoxyThePirateRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<FoxyThePirateEntity, R> {

    public FoxyThePirateRenderer(EntityRendererProvider.Context context) {
        super(context, new FoxyThePirateModel());
        withRenderLayer(new AnimatronicEyesLayer<>(this));
    }
}