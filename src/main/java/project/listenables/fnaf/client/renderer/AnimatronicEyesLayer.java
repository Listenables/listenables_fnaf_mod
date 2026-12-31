package project.listenables.fnaf.client.renderer;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import project.listenables.fnaf.entity.animatronic.AnimatronicEntity;
import project.listenables.fnaf.entity.animatronic.WitheredBonnieEntity;

final class AnimatronicEyesLayer<T extends AnimatronicEntity, R extends GeoRenderState>
        extends AutoGlowingGeoLayer<T, Void, R> {
    private static final DataTicket<Boolean> GLOWING_EYES =
            DataTicket.create("listenables_fnaf:glowing_eyes", Boolean.class);

    AnimatronicEyesLayer(GeoRenderer<T, Void, R> renderer) {
        super(renderer);
    }

    @Override
    public void addRenderData(T entity, Void relatedObject, R state, float partialTick) {
        state.addGeckolibData(GLOWING_EYES, entity instanceof WitheredBonnieEntity
                        ? project.listenables.fnaf.WorldSettings.night(entity.level()) : entity.scene()==0 && entity.isChasing());
    }

    @Override
    public void submitRenderTask(RenderPassInfo<R> pass, SubmitNodeCollector tasks) {
        R state = pass.renderState();
        if (!Boolean.TRUE.equals(state.getGeckolibData(GLOWING_EYES))) return;

        // Check the active resource packs so a missing mask stays optional across reloads.
        if (Minecraft.getInstance().getResourceManager().getResource(getTextureResource(state)).isEmpty()) return;
        super.submitRenderTask(pass, tasks);
    }
}
