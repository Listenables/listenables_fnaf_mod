// AI USED
package project.listenables.fnaf.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import project.listenables.fnaf.client.renderer.BonnieTheRabbitRenderer;
import project.listenables.fnaf.client.renderer.ChicaTheChickenRenderer;
import project.listenables.fnaf.client.renderer.FoxyThePirateRenderer;
import project.listenables.fnaf.client.renderer.FreddyFazbearRenderer;
import project.listenables.fnaf.client.renderer.GoldenFreddyRenderer;
import project.listenables.fnaf.client.renderer.PrototypeBonnieRenderer;
import project.listenables.fnaf.client.renderer.WitheredBonnieRenderer;
import project.listenables.fnaf.client.renderer.WitheredFreddyRenderer;
import project.listenables.fnaf.entity.ModEntities;
import project.listenables.fnaf.block.ModBlocks;

public class ListenableSFiveNightsAtFreddySClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
        ScareView.initialize();
        ModBlocks.playPanelBuzz = PanelBuzz::play;
        ModBlocks.playBreakerBuzz = PanelBuzz::warn;
        net.minecraft.core.Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
                project.listenables.fnaf.ListenableSFiveNightsAtFreddyS.id("decoration"),
                (net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<project.listenables.fnaf.block.DisplayData, DisplayRenderer.State>) DisplayRenderer::new);
		EntityRenderers.register(
				BuiltInClientRegistries.ENTITY_RENDERER,
				ModEntities.BONNIETHERABBIT,
				BonnieTheRabbitRenderer::new
		);
		EntityRenderers.register(
				BuiltInClientRegistries.ENTITY_RENDERER,
				ModEntities.PROTOTYPEBONNIE,
				PrototypeBonnieRenderer::new
		);
		EntityRenderers.register(
				BuiltInClientRegistries.ENTITY_RENDERER,
				ModEntities.WITHEREDBONNIE,
				WitheredBonnieRenderer::new
		);
		EntityRenderers.register(
				BuiltInClientRegistries.ENTITY_RENDERER,
				ModEntities.WITHEREDFREDDY,
				WitheredFreddyRenderer::new
		);
		EntityRenderers.register(
				BuiltInClientRegistries.ENTITY_RENDERER,
				ModEntities.CHICATHECHICKEN,
				ChicaTheChickenRenderer::new
		);
		EntityRenderers.register(
				BuiltInClientRegistries.ENTITY_RENDERER,
				ModEntities.FOXYTHEPIRATE,
				FoxyThePirateRenderer::new
		);
		EntityRenderers.register(
				BuiltInClientRegistries.ENTITY_RENDERER,
				ModEntities.FREDDYFAZBEAR,
				FreddyFazbearRenderer::new
		);
		EntityRenderers.register(
				BuiltInClientRegistries.ENTITY_RENDERER,
				ModEntities.GOLDENFREDDY,
				GoldenFreddyRenderer::new
		);
	}
}
