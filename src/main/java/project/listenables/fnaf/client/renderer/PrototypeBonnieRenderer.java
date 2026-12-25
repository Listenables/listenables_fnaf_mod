// AI USED
package project.listenables.fnaf.client.renderer;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

import project.listenables.fnaf.client.model.PrototypeBonnieModel;
import project.listenables.fnaf.entity.animatronic.PrototypeBonnieEntity;

public class PrototypeBonnieRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<PrototypeBonnieEntity, R> {

    public PrototypeBonnieRenderer(EntityRendererProvider.Context context) {
        super(context, new PrototypeBonnieModel());
        withRenderLayer(new AnimatronicEyesLayer<>(this));
    }
}
