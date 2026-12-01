package com.hoid.weaponsreworked.block.entity;

import com.hoid.weaponsreworked.block.ArmorForgeBlock;
import com.hoid.weaponsreworked.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jetbrains.annotations.Nullable;

public class ArmorForgeBlockEntity extends BlockEntity implements WorldlyContainer {

	public static final int SLOT_MOLD = 0;
	public static final int SLOT_BASE = 1;
	public static final int SLOT_MATERIAL = 2;
	public static final int SLOT_FUEL = 3;

	private final NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);

	private int meltProgress = 0;
	private int pourProgress = 0;
	private boolean moltenReady = false;
	private ItemStack moltenMaterial = ItemStack.EMPTY;
	private int moltenHeat = 0;
	private boolean pouring = false;
	private boolean readyToExtract = false;

	public boolean isMoltenReady() { return moltenReady; }
	public int getMeltProgress() { return meltProgress; }
	public boolean isReadyToExtract() { return readyToExtract; }
	public boolean isPouring() { return pouring; }
	public ItemStack getMoltenMaterial() { return moltenMaterial; }
	public ItemStack getBaseItem() { return items.get(SLOT_BASE); }

	private static final int MELT_TIME = 60;
	private static final int POUR_TIME = 40;

	public ArmorForgeBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.ARMOR_FORGE, pos, state);
	}

	public void tick() {
		if (level == null || level.isClientSide()) return;
		ServerLevel serverLevel = (ServerLevel) level;
		BlockState state = getBlockState();
		boolean lit = false;
		if (!moltenReady) {
			if (!items.get(SLOT_MATERIAL).isEmpty() && !items.get(SLOT_FUEL).isEmpty()) {
				meltProgress++;
				lit = true;

				if (serverLevel.getRandom().nextFloat() < 0.4f) {
					serverLevel.sendParticles(ParticleTypes.SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5, 1, 0.1, 0.1, 0.1, 0.02);
				}
				if (serverLevel.getRandom().nextFloat() < 0.15f) {
					serverLevel.sendParticles(ParticleTypes.FLAME, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5, 1, 0.05, 0.05, 0.05, 0.01);
				}
				if (meltProgress % 10 == 0) {
					serverLevel.playSound(null, worldPosition, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.5f, 1.0f);
				}

				if (meltProgress >= MELT_TIME) {
					moltenMaterial = items.get(SLOT_MATERIAL).copy();
					moltenHeat = fuelHeat(items.get(SLOT_FUEL));
					items.set(SLOT_MATERIAL, ItemStack.EMPTY);
					items.set(SLOT_FUEL, ItemStack.EMPTY);
					moltenReady = true;
					meltProgress = 0;
				}
			} else {
				meltProgress = 0;
			}
		} else {
			if (pouring) {
				pourProgress++;
				lit = true;

				if (pourProgress == 1) {
					serverLevel.playSound(null, worldPosition, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 0.6f, 1.2f);
				}
				serverLevel.sendParticles(ParticleTypes.FALLING_LAVA, worldPosition.getX() + 0.5, worldPosition.getY() + 0.9, worldPosition.getZ() + 0.5, 2, 0.05, 0.2, 0.05, 0.05);
				serverLevel.sendParticles(ParticleTypes.DRIPPING_LAVA, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5, 1, 0.02, 0.02, 0.02, 0.0);
				if (pourProgress % 8 == 0) {
					serverLevel.playSound(null, worldPosition, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.5f, 1.0f);
				}

				if (pourProgress >= POUR_TIME) {
					finishPour(serverLevel);
					pouring = false;
					pourProgress = 0;
				}
			}
		}
		if (state.getValue(ArmorForgeBlock.LIT) != lit) {
			level.setBlock(worldPosition, state.setValue(ArmorForgeBlock.LIT, lit), 3);
		}
		BlockState s2 = level.getBlockState(worldPosition);
		if (s2.getValue(ArmorForgeBlock.POURING) != pouring) {
			level.setBlock(worldPosition, s2.setValue(ArmorForgeBlock.POURING, pouring), 3);
		}
		setChanged();
	}

	public boolean hasValidRecipe() {
		return !getCastedResult().isEmpty();
	}

	public ItemStack getCastedResult() {
		ItemStack mold = items.get(SLOT_MOLD);
		ItemStack base = items.get(SLOT_BASE);
		if (mold.isEmpty() || base.isEmpty() || moltenMaterial.isEmpty()) return ItemStack.EMPTY;

		if (mold.getItem() != ModItems.ARMOR_MOLD) return ItemStack.EMPTY;

		Item baseItem = base.getItem();
		Item matItem = moltenMaterial.getItem();

		boolean isStone = matItem == Items.STONE || matItem == Items.COBBLESTONE;
		boolean isIron = matItem == Items.IRON_INGOT;
		boolean isGold = matItem == Items.GOLD_INGOT;
		boolean isDiamond = matItem == Items.DIAMOND;
		boolean isNetherite = matItem == Items.NETHERITE_INGOT;

		int requiredHeat = isDiamond ? 2 : (isNetherite ? 3 : 1);
		if (moltenHeat < requiredHeat) return ItemStack.EMPTY;

		// Helmets
		if (baseItem == Items.LEATHER_HELMET && isStone) return new ItemStack(ModItems.STONE_CLAD_HELMET);
		if (baseItem == ModItems.STONE_CLAD_HELMET && isIron) return new ItemStack(ModItems.IRON_COATED_HELMET);
		if (baseItem == ModItems.IRON_COATED_HELMET && isGold) return new ItemStack(ModItems.GOLD_GILDED_HELMET);
		if (baseItem == ModItems.GOLD_GILDED_HELMET && isDiamond) return new ItemStack(ModItems.DIAMOND_INFUSED_HELMET);
		if (baseItem == ModItems.DIAMOND_INFUSED_HELMET && isNetherite) return new ItemStack(ModItems.NETHERITE_FORGED_HELMET);

		// Chestplates
		if (baseItem == Items.LEATHER_CHESTPLATE && isStone) return new ItemStack(ModItems.STONE_CLAD_CHESTPLATE);
		if (baseItem == ModItems.STONE_CLAD_CHESTPLATE && isIron) return new ItemStack(ModItems.IRON_COATED_CHESTPLATE);
		if (baseItem == ModItems.IRON_COATED_CHESTPLATE && isGold) return new ItemStack(ModItems.GOLD_GILDED_CHESTPLATE);
		if (baseItem == ModItems.GOLD_GILDED_CHESTPLATE && isDiamond) return new ItemStack(ModItems.DIAMOND_INFUSED_CHESTPLATE);
		if (baseItem == ModItems.DIAMOND_INFUSED_CHESTPLATE && isNetherite) return new ItemStack(ModItems.NETHERITE_FORGED_CHESTPLATE);

		// Leggings
		if (baseItem == Items.LEATHER_LEGGINGS && isStone) return new ItemStack(ModItems.STONE_CLAD_LEGGINGS);
		if (baseItem == ModItems.STONE_CLAD_LEGGINGS && isIron) return new ItemStack(ModItems.IRON_COATED_LEGGINGS);
		if (baseItem == ModItems.IRON_COATED_LEGGINGS && isGold) return new ItemStack(ModItems.GOLD_GILDED_LEGGINGS);
		if (baseItem == ModItems.GOLD_GILDED_LEGGINGS && isDiamond) return new ItemStack(ModItems.DIAMOND_INFUSED_LEGGINGS);
		if (baseItem == ModItems.DIAMOND_INFUSED_LEGGINGS && isNetherite) return new ItemStack(ModItems.NETHERITE_FORGED_LEGGINGS);

		// Boots
		if (baseItem == Items.LEATHER_BOOTS && isStone) return new ItemStack(ModItems.STONE_CLAD_BOOTS);
		if (baseItem == ModItems.STONE_CLAD_BOOTS && isIron) return new ItemStack(ModItems.IRON_COATED_BOOTS);
		if (baseItem == ModItems.IRON_COATED_BOOTS && isGold) return new ItemStack(ModItems.GOLD_GILDED_BOOTS);
		if (baseItem == ModItems.GOLD_GILDED_BOOTS && isDiamond) return new ItemStack(ModItems.DIAMOND_INFUSED_BOOTS);
		if (baseItem == ModItems.DIAMOND_INFUSED_BOOTS && isNetherite) return new ItemStack(ModItems.NETHERITE_FORGED_BOOTS);

		return ItemStack.EMPTY;
	}

	private void finishPour(ServerLevel serverLevel) {
		if (level == null) return;
		ItemStack base = items.get(SLOT_BASE);
		if (base.isEmpty()) { moltenReady = false; moltenMaterial = ItemStack.EMPTY; return; }
		ItemStack result = getCastedResult();
		if (!result.isEmpty()) {
			result.set(DataComponents.ENCHANTMENTS, base.get(DataComponents.ENCHANTMENTS));
			result.set(DataComponents.CUSTOM_NAME, base.get(DataComponents.CUSTOM_NAME));
			result.setDamageValue(base.getDamageValue());
			items.set(SLOT_BASE, result);
			readyToExtract = true;
		}

		serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 0.4, worldPosition.getZ() + 0.5, 8, 0.15, 0.15, 0.15, 0.05);
		serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 0.4, worldPosition.getZ() + 0.5, 4, 0.1, 0.1, 0.1, 0.02);
		serverLevel.sendParticles(ParticleTypes.POOF, worldPosition.getX() + 0.5, worldPosition.getY() + 0.4, worldPosition.getZ() + 0.5, 3, 0.1, 0.1, 0.1, 0.05);
		serverLevel.playSound(null, worldPosition, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 1.0f);
		serverLevel.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.4f, 1.5f);

		moltenReady = false;
		moltenMaterial = ItemStack.EMPTY;
		moltenHeat = 0;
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
		if (stack.getItem() == ModItems.ARMOR_MOLD) {
			if (items.get(SLOT_MOLD).isEmpty()) {
				items.set(SLOT_MOLD, stack.split(1));
				setChanged();
				player.sendOverlayMessage(Component.literal("§a[Armor Forge] Armor Mold inserted."));
				return InteractionResult.CONSUME;
			} else {
				player.sendOverlayMessage(Component.literal("§c[Armor Forge] Mold slot occupied."));
			}
		}
		if (isArmorBase(stack) && items.get(SLOT_BASE).isEmpty()) {
			if (items.get(SLOT_MOLD).isEmpty()) {
				player.sendOverlayMessage(Component.literal("§c[Armor Forge] Insert an Armor Mold first!"));
				return InteractionResult.CONSUME;
			}
			items.set(SLOT_BASE, stack.split(1));
			setChanged();
			player.sendOverlayMessage(Component.literal("§a[Armor Forge] Base armor inserted."));
			return InteractionResult.CONSUME;
		}
		if (isFuel(stack) && items.get(SLOT_FUEL).isEmpty()) {
			items.set(SLOT_FUEL, stack.split(1));
			setChanged();
			player.sendOverlayMessage(Component.literal("§a[Armor Forge] Fuel inserted."));
			return InteractionResult.CONSUME;
		}
		if (isMaterial(stack) && items.get(SLOT_MATERIAL).isEmpty()) {
			if (moltenReady) {
				player.sendOverlayMessage(Component.literal("§c[Armor Forge] Molten material ready!"));
				return InteractionResult.CONSUME;
			}
			items.set(SLOT_MATERIAL, stack.split(1));
			setChanged();
			player.sendOverlayMessage(Component.literal("§a[Armor Forge] Melt material inserted."));
			return InteractionResult.CONSUME;
		}
		player.sendOverlayMessage(Component.literal("§c[Armor Forge] Invalid item or slot full."));
		return InteractionResult.PASS;
	}

	public InteractionResult useWithoutItem(Player player) {
		if (level == null || level.isClientSide()) return InteractionResult.SUCCESS;
		if (readyToExtract && !items.get(SLOT_BASE).isEmpty()) {
			ItemStack res = items.get(SLOT_BASE);
			items.set(SLOT_BASE, ItemStack.EMPTY);
			readyToExtract = false;
			if (!player.getInventory().add(res)) player.drop(res, false, Prediction.SERVER_ONLY);
			setChanged();
			player.sendOverlayMessage(Component.literal("§a[Armor Forge] Coated armor extracted."));
			return InteractionResult.CONSUME;
		}
		if (moltenReady && !items.get(SLOT_BASE).isEmpty() && !pouring) {
			if (items.get(SLOT_MOLD).isEmpty()) {
				player.sendOverlayMessage(Component.literal("§c[Armor Forge] Insert an Armor Mold to pour!"));
				level.playSound(null, worldPosition, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 1.0f, 1.0f);
				return InteractionResult.CONSUME;
			}
			if (hasValidRecipe()) {
				pouring = true;
				pourProgress = 0;
				setChanged();
				player.sendOverlayMessage(Component.literal("§e[Armor Forge] Pouring plating onto armor..."));
			} else {
				level.playSound(null, worldPosition, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 1.0f, 1.0f);
				player.sendOverlayMessage(Component.literal("§c[Armor Forge] Invalid recipe or insufficient heat tier!"));
			}
			return InteractionResult.CONSUME;
		}
		player.sendOverlayMessage(Component.literal("§7[Armor Forge] Add armor mold, base armor, material, and fuel."));
		return InteractionResult.PASS;
	}

	private boolean isArmorBase(ItemStack stack) {
		String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
		return id.contains("helmet") || id.contains("chestplate") || id.contains("leggings") || id.contains("boots");
	}

	private boolean isFuel(ItemStack stack) {
		Item it = stack.getItem();
		return it == Items.COAL || it == Items.CHARCOAL || it == Items.BLAZE_POWDER || it == Items.LAVA_BUCKET;
	}

	private boolean isMaterial(ItemStack stack) {
		Item it = stack.getItem();
		return it == Items.COBBLESTONE || it == Items.STONE || it == Items.IRON_INGOT || it == Items.GOLD_INGOT
				|| it == Items.DIAMOND || it == Items.NETHERITE_INGOT;
	}

	@Override
	public int[] getSlotsForFace(Direction direction) {
		if (direction == Direction.DOWN) return new int[]{SLOT_BASE};
		if (direction == Direction.UP) return new int[]{SLOT_MATERIAL, SLOT_FUEL};
		return new int[]{SLOT_MOLD, SLOT_BASE};
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
		if (slot == SLOT_MATERIAL) return isMaterial(stack) && !moltenReady;
		if (slot == SLOT_FUEL) return isFuel(stack);
		if (slot == SLOT_MOLD) return stack.getItem() == ModItems.ARMOR_MOLD;
		if (slot == SLOT_BASE) return isArmorBase(stack) && !items.get(SLOT_MOLD).isEmpty();
		return false;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
		return direction == Direction.DOWN && slot == SLOT_BASE && readyToExtract;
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
		if (!r.isEmpty()) {
			if (index == SLOT_BASE && items.get(SLOT_BASE).isEmpty()) readyToExtract = false;
			setChanged();
		}
		return r;
	}
	@Override
	public ItemStack removeItemNoUpdate(int index) { return ContainerHelper.takeItem(items, index); }
	@Override
	public void setItem(int index, ItemStack stack) {
		items.set(index, stack);
		if (index == SLOT_BASE && stack.isEmpty()) readyToExtract = false;
		setChanged();
	}
	@Override
	public boolean stillValid(Player player) { return Container.stillValidBlockEntity(this, player); }
	@Override
	public void clearContent() { items.clear(); }

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt("meltProgress", meltProgress);
		output.putInt("pourProgress", pourProgress);
		output.putBoolean("moltenReady", moltenReady);
		output.putInt("moltenHeat", moltenHeat);
		output.putBoolean("pouring", pouring);
		output.putBoolean("readyToExtract", readyToExtract);
		if (!moltenMaterial.isEmpty()) {
			output.putString("moltenMaterial", BuiltInRegistries.ITEM.getKey(moltenMaterial.getItem()).toString());
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		ContainerHelper.loadAllItems(input, items);
		meltProgress = input.getIntOr("meltProgress", 0);
		pourProgress = input.getIntOr("pourProgress", 0);
		moltenReady = input.getBooleanOr("moltenReady", false);
		moltenHeat = input.getIntOr("moltenHeat", 0);
		pouring = input.getBooleanOr("pouring", false);
		readyToExtract = input.getBooleanOr("readyToExtract", false);
		String mm = input.getStringOr("moltenMaterial", "");
		if (!mm.isEmpty()) {
			Item it = BuiltInRegistries.ITEM.get(Identifier.parse(mm)).map(Holder.Reference::value).orElse(Items.AIR);
			moltenMaterial = new ItemStack(it);
		} else {
			moltenMaterial = ItemStack.EMPTY;
		}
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
