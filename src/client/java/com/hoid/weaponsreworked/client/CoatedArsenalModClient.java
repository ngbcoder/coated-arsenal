package com.hoid.weaponsreworked.client;

import com.hoid.weaponsreworked.block.entity.MoldBlockEntity;
import com.hoid.weaponsreworked.client.render.CastingStationRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;

public class CoatedArsenalModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockEntityRendererRegistry.register(
				com.hoid.weaponsreworked.block.entity.ModBlockEntities.MOLD,
				CastingStationRenderer::new
		);
	}
}