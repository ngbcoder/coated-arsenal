package com.hoid.weaponsreworked.client.render;

import com.hoid.weaponsreworked.block.entity.MoldBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

public class CastingStationRenderer implements BlockEntityRenderer<MoldBlockEntity, CastingStationRenderer.State> {

	public static class State extends BlockEntityRenderState {
		public Component text = Component.empty();
	}

	private final BlockEntityRendererProvider.Context context;

	public CastingStationRenderer(BlockEntityRendererProvider.Context context) {
		this.context = context;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(MoldBlockEntity be, State state, float partialTick, Vec3 cameraPos, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumbling) {
		BlockEntityRenderState.extractBase(be, state, crumbling);
		if (be.isMoltenReady()) {
			state.text = Component.literal("Molten ready - right click to pour");
		} else if (be.getMeltProgress() > 0) {
			int pct = (int) ((be.getMeltProgress() / 60.0f) * 100);
			state.text = Component.literal("Melting... " + pct + "%");
		} else if (be.isReadyToExtract()) {
			state.text = Component.literal("Ready - right click to extract");
		} else {
			state.text = Component.literal("Casting Station");
		}
	}

	@Override
	public void submit(State state, com.mojang.blaze3d.vertex.PoseStack poseStack, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.translate(0.5, 1.5, 0.5);
		collector.submitNameTag(poseStack, new Vec3(0, 0, 0), 0, state.text, false, state.lightCoords, camera);
		poseStack.popPose();
	}

	// expose helpers on BE
}
