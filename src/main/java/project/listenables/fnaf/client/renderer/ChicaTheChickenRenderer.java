// AI USED
package project.listenables.fnaf.client.renderer;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import project.listenables.fnaf.client.model.BonnieTheRabbitModel;
import project.listenables.fnaf.client.model.ChicaTheChickenModel;
import project.listenables.fnaf.entity.animatronic.BonnieTheRabbitEntity;
import project.listenables.fnaf.entity.animatronic.ChicaTheChickenEntity;

public class ChicaTheChickenRenderer<R extends LivingEntityRenderState & GeoRenderState>
        extends GeoEntityRenderer<ChicaTheChickenEntity, R> {

    public ChicaTheChickenRenderer(EntityRendererProvider.Context context) {
        super(context, new ChicaTheChickenModel());
        withRenderLayer(new AnimatronicEyesLayer<>(this));
    }
}