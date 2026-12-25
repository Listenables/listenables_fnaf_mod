// AI USED
package project.listenables.fnaf.client.renderer;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

import project.listenables.fnaf.client.model.WitheredFreddyModel;
import project.listenables.fnaf.entity.animatronic.WitheredFreddyEntity;

public class WitheredFreddyRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<WitheredFreddyEntity, R> {

    public WitheredFreddyRenderer(EntityRendererProvider.Context context) {
        super(context, new WitheredFreddyModel());
        withRenderLayer(new AnimatronicEyesLayer<>(this));
    }
}
