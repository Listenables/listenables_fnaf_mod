// AI USED
package project.listenables.fnaf.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import project.listenables.fnaf.block.DisplayData;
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
        BlockEntityRendererRegistry.register(DisplayData.TYPE, DisplayRenderer::new);
		EntityRenderers.register(
				ModEntities.BONNIETHERABBIT,
				BonnieTheRabbitRenderer::new
		);
		EntityRenderers.register(
				ModEntities.PROTOTYPEBONNIE,
				PrototypeBonnieRenderer::new
		);
		EntityRenderers.register(
				ModEntities.WITHEREDBONNIE,
				WitheredBonnieRenderer::new
		);
		EntityRenderers.register(
				ModEntities.WITHEREDFREDDY,
				WitheredFreddyRenderer::new
		);
		EntityRenderers.register(
				ModEntities.CHICATHECHICKEN,
				ChicaTheChickenRenderer::new
		);
		EntityRenderers.register(
				ModEntities.FOXYTHEPIRATE,
				FoxyThePirateRenderer::new
		);
		EntityRenderers.register(
				ModEntities.FREDDYFAZBEAR,
				FreddyFazbearRenderer::new
		);
		EntityRenderers.register(
				ModEntities.GOLDENFREDDY,
				GoldenFreddyRenderer::new
		);
	}
}
