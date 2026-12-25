// AI USED
package project.listenables.fnaf.client.renderer;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

import project.listenables.fnaf.client.model.WitheredBonnieModel;
import project.listenables.fnaf.entity.animatronic.WitheredBonnieEntity;

public class WitheredBonnieRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<WitheredBonnieEntity, R> {

    public WitheredBonnieRenderer(EntityRendererProvider.Context context) {
        super(context, new WitheredBonnieModel());
        withRenderLayer(new AnimatronicEyesLayer<>(this));
    }
}
