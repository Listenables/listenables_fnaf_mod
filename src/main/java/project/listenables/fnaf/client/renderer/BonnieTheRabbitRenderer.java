// AI USED
package project.listenables.fnaf.client.renderer;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

import project.listenables.fnaf.client.model.BonnieTheRabbitModel;
import project.listenables.fnaf.entity.animatronic.BonnieTheRabbitEntity;

public class BonnieTheRabbitRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<BonnieTheRabbitEntity, R> {

    public BonnieTheRabbitRenderer(EntityRendererProvider.Context context) {
        super(context, new BonnieTheRabbitModel());
        withRenderLayer(new AnimatronicEyesLayer<>(this));
    }
}