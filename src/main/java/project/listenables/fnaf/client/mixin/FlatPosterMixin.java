package project.listenables.fnaf.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.PaintingRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;

@Mixin(PaintingRenderer.class)
abstract class FlatPosterMixin {
    @Shadow
    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, float x, float y,
                               float u, float v, float z, int nx, int ny, int nz, int light) {
        throw new AssertionError();
    }

    @Inject(method = "renderPainting", at = @At("HEAD"), cancellable = true)
    private void lfnaf$flatPoster(PoseStack stack, SubmitNodeCollector collector, RenderType type,
                                  int[] lights, int width, int height, TextureAtlasSprite front,
                                  TextureAtlasSprite back, CallbackInfo ci) {
        var id = front.contents().name();
        if (!id.getNamespace().equals(ListenableSFiveNightsAtFreddyS.MOD_ID)) return;
        if (!id.getPath().equals("caution_poster") && !id.getPath().equals("employee_poster")) return;

        // The wall is 1/32 block behind the painting origin. Leave a tiny gap to avoid flickering.
        float z = 1f / 32 - 1f / 512;
        collector.submitCustomGeometry(stack, RenderTypes.entityCutoutCull(front.atlasLocation()), (pose, buffer) -> {
            for (int i = 0; i < width; i++) {
                float x = i - width / 2f;
                float u = front.getU(1f - (i + 1f) / width);
                float endU = front.getU(1f - (float) i / width);
                for (int j = 0; j < height; j++) {
                    float y = j - height / 2f;
                    float v = front.getV(1f - (j + 1f) / height);
                    float endV = front.getV(1f - (float) j / height);
                    int light = lights[i + j * width];
                    vertex(pose, buffer, x + 1, y, u, endV, z, 0, 0, -1, light);
                    vertex(pose, buffer, x, y, endU, endV, z, 0, 0, -1, light);
                    vertex(pose, buffer, x, y + 1, endU, v, z, 0, 0, -1, light);
                    vertex(pose, buffer, x + 1, y + 1, u, v, z, 0, 0, -1, light);
                }
            }
        });
        ci.cancel();
    }
}
