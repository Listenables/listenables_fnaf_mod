package project.listenables.fnaf;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import project.listenables.fnaf.datagen.ModModelProvider;
import project.listenables.fnaf.datagen.ModBlockProvider;

public class ListenableSFiveNightsAtFreddySDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		var pack = fabricDataGenerator.createPack();

		pack.addProvider(ModModelProvider::new);
        pack.addProvider(ModBlockProvider::new);
	}
}
