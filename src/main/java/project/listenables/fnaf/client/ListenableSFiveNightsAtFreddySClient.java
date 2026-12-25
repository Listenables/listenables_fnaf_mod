// AI USED
package project.listenables.fnaf.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import project.listenables.fnaf.block.ModBlocks;
import project.listenables.fnaf.client.renderer.*;
import project.listenables.fnaf.entity.ModEntities;

public class ListenableSFiveNightsAtFreddySClient implements ClientModInitializer {



	@Override
	public void onInitializeClient() {
		ModBlocks.playPanelBuzz = PanelBuzz::play;
		EntityRenderers.register(ModEntities.BONNIETHERABBIT, BonnieTheRabbitRenderer::new);
		EntityRenderers.register(ModEntities.WITHEREDBONNIE, WitheredBonnieRenderer::new);
		EntityRenderers.register(ModEntities.WITHEREDFREDDY, WitheredFreddyRenderer::new);
		EntityRenderers.register(ModEntities.PROTOTYPEBONNIE, PrototypeBonnieRenderer::new);
		EntityRenderers.register(ModEntities.CHICATHECHICKEN, ChicaTheChickenRenderer::new);
		EntityRenderers.register(ModEntities.FOXYTHEPIRATE, FoxyThePirateRenderer::new);
		EntityRenderers.register(ModEntities.FREDDYFAZBEAR, FreddyFazbearRenderer::new);
		EntityRenderers.register(ModEntities.GOLDENFREDDY, GoldenFreddyRenderer::new);

	}
}
