package dev.azio.man.client;

import dev.azio.man.ManEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class ManClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(ManModel.LAYER, ManModel::createBodyLayer);
		EntityRendererRegistry.register(ManEntities.STALKER, ManRenderer::new);
		EntityRendererRegistry.register(ManEntities.AGGRESSIVE, ManRenderer::new);
	}
}
