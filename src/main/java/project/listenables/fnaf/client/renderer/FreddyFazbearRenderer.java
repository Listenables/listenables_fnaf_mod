package project.listenables.fnaf.client.renderer;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import project.listenables.fnaf.client.model.FreddyFazbearModel;
import project.listenables.fnaf.entity.animatronic.FreddyFazbearEntity;

public class FreddyFazbearRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<FreddyFazbearEntity, R> {

    public FreddyFazbearRenderer(EntityRendererProvider.Context context) {
        super(context, new FreddyFazbearModel());
        withRenderLayer(new AnimatronicEyesLayer<>(this));
        withRenderLayer(new BlackoutEyes<>(this, true));
        withRenderLayer(new BlackoutEyes<>(this, false));
    }
}