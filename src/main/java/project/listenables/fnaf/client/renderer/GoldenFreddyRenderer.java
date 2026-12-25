package project.listenables.fnaf.client.renderer;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import project.listenables.fnaf.client.model.GoldenFreddyModel;
import project.listenables.fnaf.entity.animatronic.GoldenFreddyEntity;

public class GoldenFreddyRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<GoldenFreddyEntity, R> {

    public GoldenFreddyRenderer(EntityRendererProvider.Context context) {
        super(context, new GoldenFreddyModel());
        withRenderLayer(new AnimatronicEyesLayer<>(this));
    }
}