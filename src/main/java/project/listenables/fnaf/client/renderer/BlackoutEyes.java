package project.listenables.fnaf.client.renderer;

import com.geckolib.cache.model.GeoQuad;
import com.geckolib.cache.model.GeoVertex;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.layer.builtin.CustomBoneTextureGeoLayer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.entity.animatronic.FreddyFazbearEntity;

// Reuse the exported pupil bones. The Bedrock overlay covers the outer two
// pixels of each three-pixel plane and mirrors the iris on the opposite side.
final class BlackoutEyes<R extends GeoRenderState> extends CustomBoneTextureGeoLayer<FreddyFazbearEntity, Void, R> {
    private static final DataTicket<Boolean> FLASH = DataTicket.create("lfnaf:flash", Boolean.class);
    private final boolean right;

    BlackoutEyes(GeoRenderer<FreddyFazbearEntity,Void,R> renderer, boolean right) {
        super(renderer, right ? "right_pupil" : "left_pupil",
                ListenableSFiveNightsAtFreddyS.id("textures/entity/freddy_blackout_lit.png"));
        this.right=right;
    }

    @Override public void addRenderData(FreddyFazbearEntity actor, Void unused, R state, float partialTick) {
        state.addGeckolibData(FLASH,actor.scene()==-2);
    }

    @Override public boolean shouldRenderBone(R state) {
        return Boolean.TRUE.equals(state.getGeckolibData(FLASH));
    }

    @Override protected net.minecraft.client.renderer.rendertype.RenderType getRenderType(R state, net.minecraft.resources.Identifier texture) {
        return net.minecraft.client.renderer.rendertype.RenderTypes.eyes(texture);
    }

    @Override public void renderQuad(GeoQuad quad, Matrix4f pose, Vector3f normal, VertexConsumer vertices,
                                     int light, int overlay, int color, float uScale, float vScale) {
        if (Math.abs(quad.normalX())<.5f) return;
        var source=quad.vertices();
        var mapped=new GeoVertex[source.length];
        float minZ=Float.MAX_VALUE, minY=Float.MAX_VALUE;
        for (var point:source) {
            minZ=Math.min(minZ,point.posZ());
            minY=Math.min(minY,point.posY());
        }
        for (int i=0;i<source.length;i++) {
            var point=source[i];
            boolean inside=right == (point.posZ()==minZ);
            float z=point.posZ()+(inside?(right?1:-1)/16f:0);
            mapped[i]=new GeoVertex(point.posX()-.002f,point.posY(),z,inside?1:0,point.posY()==minY?1:0);
        }
        super.renderQuad(new GeoQuad(mapped,quad.normalX(),quad.normalY(),quad.normalZ(),quad.direction()),
                pose,normal,vertices,0xf000f0,overlay,color,1,1);
    }
}
