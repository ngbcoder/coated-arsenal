package com.hoid.weaponsreworked.block.entity;

import com.hoid.weaponsreworked.block.MelterBlock;
import com.hoid.weaponsreworked.block.MoldBlock;
import com.hoid.weaponsreworked.block.PipeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

public class MelterBlockEntity extends BlockEntity implements WorldlyContainer {
	public static final int SLOT_MATERIAL = 0;
	public static final int SLOT_FUEL = 1;

	private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
	private int meltProgress = 0;
	private static final int MELT_TIME = 60;

	public MelterBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.MELTER, pos, state);
	}

	public int getMeltProgress() { return meltProgress; }

	public void tick() {
		if (level == null || level.isClientSide()) return;
		ServerLevel serverLevel = (ServerLevel) level;
		boolean lit = false;

		if (!items.get(SLOT_MATERIAL).isEmpty() && !items.get(SLOT_FUEL).isEmpty()) {
			meltProgress++;
			lit = true;

			// Particles & sounds
			if (serverLevel.getRandom().nextFloat() < 0.4f) {
				serverLevel.sendParticles(ParticleTypes.SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5, 1, 0.1, 0.1, 0.1, 0.02);
			}
			if (serverLevel.getRandom().nextFloat() < 0.15f) {
				serverLevel.sendParticles(ParticleTypes.FLAME, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, 1, 0.05, 0.05, 0.05, 0.01);
			}
			if (meltProgress % 10 == 0) {
				serverLevel.playSound(null, worldPosition, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.5f, 1.0f);
			}

			if (meltProgress >= MELT_TIME) {
				ItemStack material = items.get(SLOT_MATERIAL).copy();
				int heat = fuelHeat(items.get(SLOT_FUEL));
				if (tryTransferToMold(material, heat)) {
					items.set(SLOT_MATERIAL, ItemStack.EMPTY);
					items.set(SLOT_FUEL, ItemStack.EMPTY);
					meltProgress = 0;
				}
			}
		} else {
			meltProgress = 0;
		}

		BlockState state = getBlockState();
		if (state.hasProperty(BlockStateProperties.LIT)) {
			if (state.getValue(BlockStateProperties.LIT) != lit) {
				level.setBlock(worldPosition, state.setValue(BlockStateProperties.LIT, lit), 3);
			}
		}
		setChanged();
	}

	private boolean tryTransferToMold(ItemStack material, int heat) {
		if (level == null) return false;
		MoldBlockEntity moldBE = findConnectedMold();
		if (moldBE != null && !moldBE.isMoltenReady()) {
			moldBE.receiveMolten(material, heat);
			return true;
		}
		return false;
	}

	private MoldBlockEntity findConnectedMold() {
		if (level == null) return null;
		Set<BlockPos> visited = new HashSet<>();
		Queue<BlockPos> queue = new LinkedList<>();
		queue.add(worldPosition);
		visited.add(worldPosition);
		int guard = 0;
		while (!queue.isEmpty() && guard++ < 64) {
			BlockPos cur = queue.poll();
			for (Direction d : Direction.values()) {
				BlockPos next = cur.relative(d);
				if (visited.contains(next)) continue;
				visited.add(next);
				BlockState st = level.getBlockState(next);
				if (st.getBlock() instanceof MoldBlock) {
					BlockEntity be = level.getBlockEntity(next);
					if (be instanceof MoldBlockEntity mbe) return mbe;
				}
				if (st.getBlock() instanceof PipeBlock) {
					queue.add(next);
				}
			}
		}
		for (Direction d : Direction.values()) {
			BlockEntity be = level.getBlockEntity(worldPosition.relative(d));
			if (be instanceof MoldBlockEntity mbe) return mbe;
		}
		return null;
	}

	private int fuelHeat(ItemStack fuel) {
		Item it = fuel.getItem();
		if (it == Items.COAL || it == Items.CHARCOAL) return 1;
		if (it == Items.BLAZE_POWDER) return 2;
		if (it == Items.LAVA_BUCKET) return 3;
		return 0;
	}

	public InteractionResult useItemOn(Player player, InteractionHand hand, ItemStack stack) {
		if (level == null || level.isClientSide()) return InteractionResult.SUCCESS;
		if (isMaterial(stack) && items.get(SLOT_MATERIAL).isEmpty()) {
			items.set(SLOT_MATERIAL, stack.split(1));
			setChanged();
			player.sendOverlayMessage(Component.literal("§a[Melter] Material added."));
			return InteractionResult.CONSUME;
		}
		if (isFuel(stack) && items.get(SLOT_FUEL).isEmpty()) {
			items.set(SLOT_FUEL, stack.split(1));
			setChanged();
			player.sendOverlayMessage(Component.literal("§a[Melter] Fuel added."));
			return InteractionResult.CONSUME;
		}
		player.sendOverlayMessage(Component.literal("§c[Melter] Slot occupied or invalid item."));
		return InteractionResult.PASS;
	}

	private boolean isMaterial(ItemStack stack) {
		Item it = stack.getItem();
		return it == Items.COBBLESTONE || it == Items.STONE || it == Items.IRON_INGOT || it == Items.GOLD_INGOT
				|| it == Items.DIAMOND || it == Items.NETHERITE_INGOT;
	}

	private boolean isFuel(ItemStack stack) {
		Item it = stack.getItem();
		return it == Items.COAL || it == Items.CHARCOAL || it == Items.BLAZE_POWDER || it == Items.LAVA_BUCKET;
	}

	@Override
	public int[] getSlotsForFace(Direction direction) {
		return new int[]{SLOT_MATERIAL, SLOT_FUEL};
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
		if (slot == SLOT_MATERIAL) return isMaterial(stack);
		if (slot == SLOT_FUEL) return isFuel(stack);
		return false;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
		return false;
	}

	@Override
	public int getContainerSize() { return items.size(); }
	@Override
	public boolean isEmpty() { for (ItemStack s : items) if (!s.isEmpty()) return false; return true; }
	@Override
	public ItemStack getItem(int index) { return items.get(index); }
	@Override
	public ItemStack removeItem(int index, int count) {
		ItemStack r = ContainerHelper.removeItem(items, index, count);
		if (!r.isEmpty()) setChanged();
		return r;
	}
	@Override
	public ItemStack removeItemNoUpdate(int index) { return ContainerHelper.takeItem(items, index); }
	@Override
	public void setItem(int index, ItemStack stack) { items.set(index, stack); setChanged(); }
	@Override
	public boolean stillValid(Player player) { return Container.stillValidBlockEntity(this, player); }
	@Override
	public void clearContent() { items.clear(); }

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt("meltProgress", meltProgress);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		ContainerHelper.loadAllItems(input, items);
		meltProgress = input.getIntOr("meltProgress", 0);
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
