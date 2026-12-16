// AI USED
package project.listenables.fnaf.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import project.listenables.fnaf.client.renderer.ChicaTheChickenRenderer;
import project.listenables.fnaf.client.renderer.FoxyThePirateRenderer;
import project.listenables.fnaf.client.renderer.FreddyFazbearRenderer;
import project.listenables.fnaf.client.renderer.GoldenFreddyRenderer;
import project.listenables.fnaf.entity.ModEntities;
import project.listenables.fnaf.client.renderer.BonnieTheRabbitRenderer;

public class ListenableSFiveNightsAtFreddySClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		EntityRenderers.register(
				BuiltInClientRegistries.ENTITY_RENDERER,
				ModEntities.BONNIETHERABBIT,
				BonnieTheRabbitRenderer::new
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