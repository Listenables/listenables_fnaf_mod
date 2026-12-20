// AI USED
package project.listenables.fnaf.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import project.listenables.fnaf.client.renderer.ChicaTheChickenRenderer;
import project.listenables.fnaf.client.renderer.FoxyThePirateRenderer;
import project.listenables.fnaf.client.renderer.FreddyFazbearRenderer;
import project.listenables.fnaf.client.renderer.GoldenFreddyRenderer;
import project.listenables.fnaf.entity.ModEntities;
import project.listenables.fnaf.client.renderer.BonnieTheRabbitRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
public class ListenableSFiveNightsAtFreddySClient implements ClientModInitializer {



	@Override
	public void onInitializeClient() {
		EntityRenderers.register(ModEntities.BONNIETHERABBIT, BonnieTheRabbitRenderer::new);
		EntityRenderers.register(ModEntities.CHICATHECHICKEN, ChicaTheChickenRenderer::new);
		EntityRenderers.register(ModEntities.FOXYTHEPIRATE, FoxyThePirateRenderer::new);
		EntityRenderers.register(ModEntities.FREDDYFAZBEAR, FreddyFazbearRenderer::new);
		EntityRenderers.register(ModEntities.GOLDENFREDDY, GoldenFreddyRenderer::new);

	}
}