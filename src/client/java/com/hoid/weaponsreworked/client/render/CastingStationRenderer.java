package com.hoid.weaponsreworked.client.render;

import com.hoid.weaponsreworked.block.entity.CastingStationBlockEntity;
import com.hoid.weaponsreworked.block.entity.MoldBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public class CastingStationRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, CastingStationRenderer.State> {

	public static class State extends BlockEntityRenderState {
		public Component title = Component.literal("§b[ Coated Foundry ]");
		public Component status = Component.literal("§7Idle");
		public boolean moltenReady = false;
		public boolean melting = false;
		public boolean pouring = false;
		public boolean readyToExtract = false;
		public final ItemStackRenderState baseItemState = new ItemStackRenderState();
		public final BlockModelRenderState moltenBlockState = new BlockModelRenderState();
		public final ItemStackRenderState slot0State = new ItemStackRenderState(); // Mold
		public final ItemStackRenderState slot1State = new ItemStackRenderState(); // Base
		public final ItemStackRenderState slot2State = new ItemStackRenderState(); // Material
		public final ItemStackRenderState slot3State = new ItemStackRenderState(); // Fuel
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
	public void extractRenderState(T be, State state, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumbling) {
		BlockEntityRenderState.extractBase(be, state, crumbling);

		boolean moltenReady = false;
		int meltProgress = 0;
		boolean readyToExtract = false;
		boolean pouring = false;
		ItemStack baseStack = ItemStack.EMPTY;

		ItemStack slot0 = ItemStack.EMPTY;
		ItemStack slot1 = ItemStack.EMPTY;
		ItemStack slot2 = ItemStack.EMPTY;
		ItemStack slot3 = ItemStack.EMPTY;

		if (be instanceof MoldBlockEntity mold) {
			moltenReady = mold.isMoltenReady();
			meltProgress = mold.getMeltProgress();
			readyToExtract = mold.isReadyToExtract();
			pouring = mold.isPouring();
			baseStack = mold.getBaseItem();
			slot0 = mold.getItem(0);
			slot1 = mold.getItem(1);
			slot2 = mold.getItem(2);
			slot3 = mold.getItem(3);
		} else if (be instanceof CastingStationBlockEntity station) {
			moltenReady = station.isMoltenReady();
			meltProgress = station.getMeltProgress();
			readyToExtract = station.isReadyToExtract();
			pouring = station.isPouring();
			baseStack = station.getBaseItem();
			slot0 = station.getItem(0);
			slot1 = station.getItem(1);
			slot2 = station.getItem(2);
			slot3 = station.getItem(3);
		}

		state.moltenReady = moltenReady;
		state.melting = meltProgress > 0;
		state.pouring = pouring;
		state.readyToExtract = readyToExtract;

		if (moltenReady) {
			state.status = Component.literal("§aMolten Ready - Right Click to Pour");
		} else if (meltProgress > 0) {
			int pct = (int) ((meltProgress / 60.0f) * 100);
			state.status = Component.literal("§eMelting... " + pct + "%");
		} else if (readyToExtract) {
			state.status = Component.literal("§aFinished - Right Click to Extract");
		} else {
			state.status = Component.literal("§7Ready for Materials & Fuel");
		}

		if (!baseStack.isEmpty() && be.getLevel() != null) {
			context.itemModelResolver().updateForTopItem(state.baseItemState, baseStack, ItemDisplayContext.GROUND, be.getLevel(), null, 0);
		} else {
			state.baseItemState.clear();
		}

		// Update block model render state with glowing magma block for realistic molten metal/lava
		context.blockModelResolver().update(state.moltenBlockState, Blocks.MAGMA_BLOCK.defaultBlockState(), BlockDisplayContext.create());

		if (!slot0.isEmpty() && be.getLevel() != null) context.itemModelResolver().updateForTopItem(state.slot0State, slot0, ItemDisplayContext.GROUND, be.getLevel(), null, 0);
		else state.slot0State.clear();

		if (!slot1.isEmpty() && be.getLevel() != null) context.itemModelResolver().updateForTopItem(state.slot1State, slot1, ItemDisplayContext.GROUND, be.getLevel(), null, 0);
		else state.slot1State.clear();

		if (!slot2.isEmpty() && be.getLevel() != null) context.itemModelResolver().updateForTopItem(state.slot2State, slot2, ItemDisplayContext.GROUND, be.getLevel(), null, 0);
		else state.slot2State.clear();

		if (!slot3.isEmpty() && be.getLevel() != null) context.itemModelResolver().updateForTopItem(state.slot3State, slot3, ItemDisplayContext.GROUND, be.getLevel(), null, 0);
		else state.slot3State.clear();
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		// HologUI Title Name-tag
		poseStack.pushPose();
		poseStack.translate(0.5, 1.9, 0.5);
		collector.submitNameTag(poseStack, new Vec3(0, 0, 0), 0, state.title, false, state.lightCoords, camera);
		poseStack.popPose();

		// HologUI Status Name-tag
		poseStack.pushPose();
		poseStack.translate(0.5, 1.6, 0.5);
		collector.submitNameTag(poseStack, new Vec3(0, 0, 0), 0, state.status, false, state.lightCoords, camera);
		poseStack.popPose();

		// Floating Slot Icons (Holographic ring above block)
		double radius = 0.35;
		long time = System.currentTimeMillis();
		float angleOffset = (float) (time / 1000.0 * 45.0);

		ItemStackRenderState[] slots = {state.slot0State, state.slot1State, state.slot2State, state.slot3State};
		for (int i = 0; i < 4; i++) {
			if (!slots[i].isEmpty()) {
				double angle = Math.toRadians(angleOffset + (i * 90.0));
				double dx = Math.cos(angle) * radius;
				double dz = Math.sin(angle) * radius;

				poseStack.pushPose();
				poseStack.translate(0.5 + dx, 1.3, 0.5 + dz);
				poseStack.scale(0.35f, 0.35f, 0.35f);
				poseStack.rotateDegrees(Axis.YP, (float)(-angleOffset - (i * 90.0)));
				slots[i].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				poseStack.popPose();
			}
		}

	// In-mold base item rendering (fitted nicely inside lower mold basin)
		if (!state.baseItemState.isEmpty()) {
			poseStack.pushPose();
			poseStack.translate(0.5, 0.18, 0.5);
			poseStack.rotateDegrees(Axis.XP, 90);
			poseStack.scale(0.5f, 0.5f, 0.5f);
			state.baseItemState.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}

		// Upper molten liquid pool (snugly nested inside upper basin floor)
		if (state.melting || state.moltenReady || state.pouring) {
			poseStack.pushPose();
			poseStack.translate(0.3f, 0.55f, 0.3f);
			poseStack.scale(0.4f, 0.15f, 0.4f);
			state.moltenBlockState.submit(poseStack, collector, 15728880, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}

		// Pouring liquid stream render (connected from upper basin down to lower mold)
		if (state.pouring) {
			poseStack.pushPose();
			poseStack.translate(0.4f, 0.2f, 0.4f);
			poseStack.scale(0.2f, 0.4f, 0.2f);
			state.moltenBlockState.submit(poseStack, collector, 15728880, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}
}
