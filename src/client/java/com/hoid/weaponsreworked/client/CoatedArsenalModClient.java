package com.hoid.weaponsreworked.client;

import com.hoid.weaponsreworked.block.entity.ModBlockEntities;
import com.hoid.weaponsreworked.client.render.CastingStationRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;

public class CoatedArsenalModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockEntityRendererRegistry.register(
				ModBlockEntities.MOLD,
				CastingStationRenderer::new
		);
		BlockEntityRendererRegistry.register(
				ModBlockEntities.CASTING_STATION,
				CastingStationRenderer::new
		);
	}
}
