package com.hoid.weaponsreworked.block.entity;

import com.hoid.weaponsreworked.block.CastingStationBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CastingStationBlockEntity extends BlockEntity implements Container {

	public static final int SLOT_MOLD = 0;
	public static final int SLOT_BASE = 1;
	public static final int SLOT_MATERIAL = 2;
	public static final int SLOT_FUEL = 3;

	private final net.minecraft.core.NonNullList<ItemStack> items = net.minecraft.core.NonNullList.withSize(4, ItemStack.EMPTY);

	private int meltProgress = 0;
	private int pourProgress = 0;
	private int moltenFluidAmount = 0;
	private String moltenFluidType = "";

	public CastingStationBlockEntity(BlockPos pos, BlockState state) {
		super(com.hoid.weaponsreworked.block.entity.ModBlockEntities.CASTING_STATION, pos, state);
	}

	public void tick() {
		// Phase 5: implement melt/pour logic.
	}

	public net.minecraft.world.InteractionResult useItemOn(Player player, net.minecraft.world.InteractionHand hand, ItemStack stack) {
		// Phase 5: insert mold/base/material/fuel.
		return net.minecraft.world.InteractionResult.PASS;
	}

	public net.minecraft.world.InteractionResult useWithoutItem(Player player) {
		// Phase 5: pour trigger / extract.
		return net.minecraft.world.InteractionResult.PASS;
	}

	// Container
	@Override
	public int getContainerSize() { return items.size(); }

	@Override
	public boolean isEmpty() {
		for (ItemStack s : items) if (!s.isEmpty()) return false;
		return true;
	}

	@Override
	public ItemStack getItem(int index) { return items.get(index); }

	@Override
	public ItemStack removeItem(int index, int count) {
		ItemStack r = ContainerHelper.removeItem(items, index, count);
		if (!r.isEmpty()) setChanged();
		return r;
	}

	@Override
	public ItemStack removeItemNoUpdate(int index) {
		return ContainerHelper.takeItem(items, index);
	}

	@Override
	public void setItem(int index, ItemStack stack) {
		items.set(index, stack);
		setChanged();
	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		items.clear();
	}

	// NBT
	@Override
	protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt("meltProgress", meltProgress);
		output.putInt("pourProgress", pourProgress);
		output.putInt("moltenFluidAmount", moltenFluidAmount);
		output.putString("moltenFluidType", moltenFluidType);
	}

	@Override
	protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
		super.loadAdditional(input);
		ContainerHelper.loadAllItems(input, items);
		meltProgress = input.getIntOr("meltProgress", 0);
		pourProgress = input.getIntOr("pourProgress", 0);
		moltenFluidAmount = input.getIntOr("moltenFluidAmount", 0);
		moltenFluidType = input.getStringOr("moltenFluidType", "");
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveWithoutMetadata(registries);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}