package project.listenables.fnaf.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.*;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import project.listenables.fnaf.ListenableSFiveNightsAtFreddyS;
import project.listenables.fnaf.block.*;
import project.listenables.fnaf.item.ModItems;
import java.util.ArrayList;

final class DisplayRenderer implements BlockEntityRenderer<DisplayData, DisplayRenderer.State> {
    private final ItemModelResolver resolver;
    DisplayRenderer(BlockEntityRendererProvider.Context ctx) { resolver = ctx.itemModelResolver(); }

    record Part(ItemStackRenderState item, int turn, boolean onPlate) {}
    static final class State extends BlockEntityRenderState {
        final ArrayList<Part> parts = new ArrayList<>();
        final ArrayList<BlockStateModelPart> plush = new ArrayList<>();
        int x, z, angle, tilt;
    }
    @Override public State createRenderState() { return new State(); }

    private void add(DisplayData data, State state, ItemStack stack, String model, int turn, boolean plate) {
        if (model != null) stack.set(DataComponents.ITEM_MODEL, ListenableSFiveNightsAtFreddyS.id(model));
        var render = new ItemStackRenderState();
        resolver.updateForTopItem(render, stack, plate ? ItemDisplayContext.FIXED : ItemDisplayContext.NONE,
                data.getLevel(), null, (int)data.getBlockPos().asLong());
        state.parts.add(new Part(render, turn, plate));
    }

    @Override public void extractRenderState(DisplayData data, State state, float partial, Vec3 camera,
                                             ModelFeatureRenderer.CrumblingOverlay damage) {
        BlockEntityRenderer.super.extractRenderState(data,state,partial,camera,damage);
        state.parts.clear();
        state.plush.clear();
        var block = data.getBlockState().getBlock();
        boolean wall = block == ModBlocks.PIZZA;
        state.x = wall ? 0 : data.x;
        state.z = data.z;
        state.angle = data.rotation;
        state.tilt = wall ? data.tilt : 0;
        if (block == ModBlocks.PLUSH) {
            var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(data.getBlockState());
            model.collectParts(RandomSource.create(42L), state.plush);
            return;
        }
        if (block == ModBlocks.PAPER) {
            for (int i=0; i<20; i++) if ((data.papers & (1<<i)) != 0)
                add(data,state,new ItemStack(block),"paper_"+i+"_"+Math.floorMod(data.getBlockPos().hashCode()+i,6),0,false);
            return;
        }
        add(data,state,new ItemStack(block),wall ? "pizza_"+(data.variant+1) : null,0,false);
        for (int i=0; i<4; i++) {
            ItemStack stack = data.items[i];
            if (stack.isEmpty()) continue;
            if (block == ModBlocks.PLATE) add(data,state,stack,null,0,true);
            else add(data,state,new ItemStack(block),"slice_"+ModItems.SLICES.indexOf(stack.getItem()),i*90,false);
        }
    }

    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(.5f+state.x/16f,.5f,.5f+state.z/16f);
        pose.mulPose(Axis.YP.rotationDegrees(-22.5f * state.angle));
        if (state.tilt!=0) pose.mulPose(Axis.ZP.rotationDegrees(22.5f * state.tilt));
        if (!state.plush.isEmpty()) {
            pose.translate(-.5f, -.5f, -.5f);
            collector.submitBlockModel(pose, Sheets.cutoutBlockItemSheet(), state.plush,
                    BlockModelRenderState.EMPTY_TINTS, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        }
        for (var part : state.parts) {
            pose.pushPose();
            if (part.onPlate) {
                // After rotation, the model's local Z axis points up. Rest its lowest face on the plate.
                var bounds = part.item.getModelBoundingBox();
                float scale = .4f;
                double bottom = Double.isFinite(bounds.minZ) ? bounds.minZ : 0;
                pose.translate(0, -7.0 / 16 + .001 - bottom * scale, 0);
                pose.mulPose(Axis.XP.rotationDegrees(-90));
                pose.scale(scale, scale, scale);
            } else if (part.turn!=0) pose.mulPose(Axis.YP.rotationDegrees(-part.turn));
            part.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        pose.popPose();
    }
}
