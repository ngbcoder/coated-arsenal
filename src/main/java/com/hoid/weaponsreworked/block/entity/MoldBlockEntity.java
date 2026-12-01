package com.hoid.weaponsreworked.block.entity;

import com.hoid.weaponsreworked.block.MelterBlock;
import com.hoid.weaponsreworked.block.MoldBlock;
import com.hoid.weaponsreworked.block.ModBlocks;
import com.hoid.weaponsreworked.block.PipeBlock;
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

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

public class MoldBlockEntity extends BlockEntity implements WorldlyContainer {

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

	public void receiveMolten(ItemStack material, int heat) {
		this.moltenMaterial = material;
		this.moltenHeat = heat;
		this.moltenReady = true;
		setChanged();
	}

	private static final int MELT_TIME = 60;
	private static final int POUR_TIME = 40;

	public MoldBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.MOLD, pos, state);
	}

	private void updateMoldType() {
		if (level == null) return;
		BlockState state = getBlockState();
		MoldBlock.MoldType mt = MoldBlock.MoldType.NONE;
		if (!items.get(SLOT_MOLD).isEmpty()) {
			Item m = items.get(SLOT_MOLD).getItem();
			if (m == ModItems.WEAPON_MOLD) mt = MoldBlock.MoldType.WEAPON;
			else if (m == ModItems.MECHANICAL_MOLD) mt = MoldBlock.MoldType.MECHANICAL;
			else if (m == ModItems.TOOL_MOLD) mt = MoldBlock.MoldType.TOOL;
		}
		if (state.getValue(MoldBlock.MOLD_TYPE) != mt) {
			level.setBlock(worldPosition, state.setValue(MoldBlock.MOLD_TYPE, mt), 3);
		}
	}

	public void tick() {
		if (level == null || level.isClientSide()) return;
		ServerLevel serverLevel = (ServerLevel) level;
		updateMoldType();
		BlockState state = getBlockState();
		boolean lit = false;
		if (!moltenReady) {
			if (!items.get(SLOT_MATERIAL).isEmpty() && !items.get(SLOT_FUEL).isEmpty()) {
				meltProgress++;
				lit = true;

				// Melting particles & sounds at mold and connected melters
				spawnMeltingEffects(serverLevel);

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

				// Pouring particles & sounds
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
		if (state.getValue(MoldBlock.LIT) != lit) {
			level.setBlock(worldPosition, state.setValue(MoldBlock.LIT, lit), 3);
		}
		BlockState s2 = level.getBlockState(worldPosition);
		if (s2.getValue(MoldBlock.POURING) != pouring) {
			level.setBlock(worldPosition, s2.setValue(MoldBlock.POURING, pouring), 3);
		}
		setChanged();
	}

	private void spawnMeltingEffects(ServerLevel serverLevel) {
		if (serverLevel.getRandom().nextFloat() < 0.4f) {
			serverLevel.sendParticles(ParticleTypes.SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5, 1, 0.1, 0.1, 0.1, 0.02);
		}
		if (serverLevel.getRandom().nextFloat() < 0.15f) {
			serverLevel.sendParticles(ParticleTypes.FLAME, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5, 1, 0.05, 0.05, 0.05, 0.01);
		}
		if (meltProgress % 10 == 0) {
			serverLevel.playSound(null, worldPosition, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.5f, 1.0f);
		}

		Set<BlockPos> visited = new HashSet<>();
		Queue<BlockPos> queue = new LinkedList<>();
		queue.add(worldPosition);
		visited.add(worldPosition);
		int guard = 0;
		while (!queue.isEmpty() && guard++ < 32) {
			BlockPos cur = queue.poll();
			for (Direction d : Direction.values()) {
				BlockPos next = cur.relative(d);
				if (visited.contains(next)) continue;
				visited.add(next);
				BlockState st = serverLevel.getBlockState(next);
				if (st.getBlock() instanceof MelterBlock) {
					serverLevel.sendParticles(ParticleTypes.SMOKE, next.getX() + 0.5, next.getY() + 1.1, next.getZ() + 0.5, 1, 0.1, 0.1, 0.1, 0.02);
					serverLevel.sendParticles(ParticleTypes.FLAME, next.getX() + 0.5, next.getY() + 1.0, next.getZ() + 0.5, 1, 0.05, 0.05, 0.05, 0.01);
					if (meltProgress % 10 == 0) {
						serverLevel.playSound(null, next, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.5f, 1.0f);
					}
				} else if (st.getBlock() instanceof PipeBlock) {
					queue.add(next);
				}
			}
		}
	}

	public boolean hasValidRecipe() {
		return !getCastedResult().isEmpty();
	}

	public ItemStack getCastedResult() {
		ItemStack mold = items.get(SLOT_MOLD);
		ItemStack base = items.get(SLOT_BASE);
		if (mold.isEmpty() || base.isEmpty() || moltenMaterial.isEmpty()) return ItemStack.EMPTY;

		Item moldItem = mold.getItem();
		Item baseItem = base.getItem();
		Item matItem = moltenMaterial.getItem();

		boolean isStone = matItem == Items.STONE || matItem == Items.COBBLESTONE;
		boolean isIron = matItem == Items.IRON_INGOT;
		boolean isGold = matItem == Items.GOLD_INGOT;
		boolean isDiamond = matItem == Items.DIAMOND;
		boolean isNetherite = matItem == Items.NETHERITE_INGOT;

		int requiredHeat = isDiamond ? 2 : (isNetherite ? 3 : 1);
		if (moltenHeat < requiredHeat) return ItemStack.EMPTY;

		// Weapon mold (Swords, Tridents, Maces, Spears, Daggers)
		if (moldItem == ModItems.WEAPON_MOLD) {
			if (baseItem == Items.WOODEN_SWORD && isStone) return new ItemStack(ModItems.STONE_CLAD_SWORD);
			if (baseItem == ModItems.STONE_CLAD_SWORD && isIron) return new ItemStack(ModItems.IRON_COATED_SWORD);
			if (baseItem == ModItems.IRON_COATED_SWORD && isGold) return new ItemStack(ModItems.GOLD_GILDED_SWORD);
			if (baseItem == ModItems.GOLD_GILDED_SWORD && isDiamond) return new ItemStack(ModItems.DIAMOND_INFUSED_SWORD);
			if (baseItem == ModItems.DIAMOND_INFUSED_SWORD && isNetherite) return new ItemStack(ModItems.NETHERITE_FORGED_SWORD);

			if (baseItem == Items.TRIDENT && isStone) return new ItemStack(ModItems.STONE_CLAD_TRIDENT);
			if (baseItem == ModItems.STONE_CLAD_TRIDENT && isIron) return new ItemStack(ModItems.IRON_COATED_TRIDENT);
			if (baseItem == ModItems.IRON_COATED_TRIDENT && isGold) return new ItemStack(ModItems.GOLD_GILDED_TRIDENT);
			if (baseItem == ModItems.GOLD_GILDED_TRIDENT && isDiamond) return new ItemStack(ModItems.DIAMOND_INFUSED_TRIDENT);
			if (baseItem == ModItems.DIAMOND_INFUSED_TRIDENT && isNetherite) return new ItemStack(ModItems.NETHERITE_FORGED_TRIDENT);

			if (baseItem == Items.MACE && isStone) return new ItemStack(ModItems.STONE_CLAD_MACE);
			if (baseItem == ModItems.STONE_CLAD_MACE && isIron) return new ItemStack(ModItems.IRON_COATED_MACE);
			if (baseItem == ModItems.IRON_COATED_MACE && isGold) return new ItemStack(ModItems.GOLD_GILDED_MACE);
			if (baseItem == ModItems.GOLD_GILDED_MACE && isDiamond) return new ItemStack(ModItems.DIAMOND_INFUSED_MACE);
			if (baseItem == ModItems.DIAMOND_INFUSED_MACE && isNetherite) return new ItemStack(ModItems.NETHERITE_FORGED_MACE);

			if (baseItem == Items.BONE && isStone) return new ItemStack(ModItems.STONE_CLAD_SPEAR);
			if (baseItem == ModItems.STONE_CLAD_SPEAR && isIron) return new ItemStack(ModItems.IRON_COATED_SPEAR);
			if (baseItem == ModItems.IRON_COATED_SPEAR && isGold) return new ItemStack(ModItems.GOLD_GILDED_SPEAR);
			if (baseItem == ModItems.GOLD_GILDED_SPEAR && isDiamond) return new ItemStack(ModItems.DIAMOND_INFUSED_SPEAR);
			if (baseItem == ModItems.DIAMOND_INFUSED_SPEAR && isNetherite) return new ItemStack(ModItems.NETHERITE_FORGED_SPEAR);

			if (baseItem == Items.STICK && isStone) return new ItemStack(ModItems.STONE_CLAD_DAGGER);
			if (baseItem == ModItems.STONE_CLAD_DAGGER && isIron) return new ItemStack(ModItems.IRON_COATED_DAGGER);
			if (baseItem == ModItems.IRON_COATED_DAGGER && isGold) return new ItemStack(ModItems.GOLD_GILDED_DAGGER);
			if (baseItem == ModItems.GOLD_GILDED_DAGGER && isDiamond) return new ItemStack(ModItems.DIAMOND_INFUSED_DAGGER);
			if (baseItem == ModItems.DIAMOND_INFUSED_DAGGER && isNetherite) return new ItemStack(ModItems.NETHERITE_FORGED_DAGGER);
		}

		// Tool mold
		if (moldItem == ModItems.TOOL_MOLD) {
			if (baseItem == Items.WOODEN_PICKAXE && isStone) return new ItemStack(ModItems.STONE_CLAD_PICKAXE);
			if (baseItem == ModItems.STONE_CLAD_PICKAXE && isIron) return new ItemStack(ModItems.IRON_COATED_PICKAXE);
			if (baseItem == ModItems.IRON_COATED_PICKAXE && isGold) return new ItemStack(ModItems.GOLD_GILDED_PICKAXE);
			if (baseItem == ModItems.GOLD_GILDED_PICKAXE && isDiamond) return new ItemStack(ModItems.DIAMOND_INFUSED_PICKAXE);
			if (baseItem == ModItems.DIAMOND_INFUSED_PICKAXE && isNetherite) return new ItemStack(ModItems.NETHERITE_FORGED_PICKAXE);

			if (baseItem == Items.WOODEN_SHOVEL && isStone) return new ItemStack(ModItems.STONE_CLAD_SHOVEL);
			if (baseItem == ModItems.STONE_CLAD_SHOVEL && isIron) return new ItemStack(ModItems.IRON_COATED_SHOVEL);
			if (baseItem == ModItems.IRON_COATED_SHOVEL && isGold) return new ItemStack(ModItems.GOLD_GILDED_SHOVEL);
			if (baseItem == ModItems.GOLD_GILDED_SHOVEL && isDiamond) return new ItemStack(ModItems.DIAMOND_INFUSED_SHOVEL);
			if (baseItem == ModItems.DIAMOND_INFUSED_SHOVEL && isNetherite) return new ItemStack(ModItems.NETHERITE_FORGED_SHOVEL);

			if (baseItem == Items.WOODEN_AXE && isStone) return new ItemStack(ModItems.STONE_CLAD_AXE);
			if (baseItem == ModItems.STONE_CLAD_AXE && isIron) return new ItemStack(ModItems.IRON_COATED_AXE);
			if (baseItem == ModItems.IRON_COATED_AXE && isGold) return new ItemStack(ModItems.GOLD_GILDED_AXE);
			if (baseItem == ModItems.GOLD_GILDED_AXE && isDiamond) return new ItemStack(ModItems.DIAMOND_INFUSED_AXE);
			if (baseItem == ModItems.DIAMOND_INFUSED_AXE && isNetherite) return new ItemStack(ModItems.NETHERITE_FORGED_AXE);

			if (baseItem == Items.WOODEN_HOE && isStone) return new ItemStack(ModItems.STONE_CLAD_HOE);
			if (baseItem == ModItems.STONE_CLAD_HOE && isIron) return new ItemStack(ModItems.IRON_COATED_HOE);
			if (baseItem == ModItems.IRON_COATED_HOE && isGold) return new ItemStack(ModItems.GOLD_GILDED_HOE);
			if (baseItem == ModItems.GOLD_GILDED_HOE && isDiamond) return new ItemStack(ModItems.DIAMOND_INFUSED_HOE);
			if (baseItem == ModItems.DIAMOND_INFUSED_HOE && isNetherite) return new ItemStack(ModItems.NETHERITE_FORGED_HOE);
		}

		// Mechanical mold (Pistons)
		if (moldItem == ModItems.MECHANICAL_MOLD) {
			if (baseItem == Items.PISTON && isStone) return new ItemStack(ModBlocks.STONE_CLAD_PISTON);
			if (baseItem == ModBlocks.STONE_CLAD_PISTON.asItem() && isIron) return new ItemStack(ModBlocks.IRON_COATED_PISTON);
			if (baseItem == ModBlocks.IRON_COATED_PISTON.asItem() && isGold) return new ItemStack(ModBlocks.GOLD_GILDED_PISTON);
			if (baseItem == ModBlocks.GOLD_GILDED_PISTON.asItem() && isDiamond) return new ItemStack(ModBlocks.DIAMOND_INFUSED_PISTON);
			if (baseItem == ModBlocks.DIAMOND_INFUSED_PISTON.asItem() && isNetherite) return new ItemStack(ModBlocks.NETHERITE_FORGED_PISTON);

			if (baseItem == Items.STICKY_PISTON && isStone) return new ItemStack(ModBlocks.STONE_CLAD_STICKY_PISTON);
			if (baseItem == ModBlocks.STONE_CLAD_STICKY_PISTON.asItem() && isIron) return new ItemStack(ModBlocks.IRON_COATED_STICKY_PISTON);
			if (baseItem == ModBlocks.IRON_COATED_STICKY_PISTON.asItem() && isGold) return new ItemStack(ModBlocks.GOLD_GILDED_STICKY_PISTON);
			if (baseItem == ModBlocks.GOLD_GILDED_STICKY_PISTON.asItem() && isDiamond) return new ItemStack(ModBlocks.DIAMOND_INFUSED_STICKY_PISTON);
			if (baseItem == ModBlocks.DIAMOND_INFUSED_STICKY_PISTON.asItem() && isNetherite) return new ItemStack(ModBlocks.NETHERITE_FORGED_STICKY_PISTON);
		}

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

		// Hardening particles & sounds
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
		if (stack.getItem() == ModItems.WEAPON_MOLD || stack.getItem() == ModItems.MECHANICAL_MOLD || stack.getItem() == ModItems.TOOL_MOLD) {
			if (items.get(SLOT_MOLD).isEmpty()) {
				items.set(SLOT_MOLD, stack.split(1));
				updateMoldType();
				setChanged();
				player.sendOverlayMessage(Component.literal("§a[Foundry] Mold inserted."));
				return InteractionResult.CONSUME;
			} else {
				player.sendOverlayMessage(Component.literal("§c[Foundry] Mold slot is already occupied."));
			}
		}
		if (isBaseItem(stack) && items.get(SLOT_BASE).isEmpty()) {
			if (items.get(SLOT_MOLD).isEmpty()) {
				player.sendOverlayMessage(Component.literal("§c[Foundry] Insert a mold before placing a base item!"));
				return InteractionResult.CONSUME;
			}
			items.set(SLOT_BASE, stack.split(1));
			setChanged();
			player.sendOverlayMessage(Component.literal("§a[Foundry] Base item inserted."));
			return InteractionResult.CONSUME;
		}
		if (isFuel(stack) && items.get(SLOT_FUEL).isEmpty()) {
			items.set(SLOT_FUEL, stack.split(1));
			setChanged();
			player.sendOverlayMessage(Component.literal("§a[Foundry] Fuel inserted."));
			return InteractionResult.CONSUME;
		}
		if (isMaterial(stack) && items.get(SLOT_MATERIAL).isEmpty()) {
			if (moltenReady) {
				player.sendOverlayMessage(Component.literal("§c[Foundry] Molten material is already ready!"));
				return InteractionResult.CONSUME;
			}
			items.set(SLOT_MATERIAL, stack.split(1));
			setChanged();
			player.sendOverlayMessage(Component.literal("§a[Foundry] Melt material inserted."));
			return InteractionResult.CONSUME;
		}
		player.sendOverlayMessage(Component.literal("§c[Foundry] Invalid item for this station or slot full."));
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
			player.sendOverlayMessage(Component.literal("§a[Foundry] Item extracted."));
			return InteractionResult.CONSUME;
		}
		if (moltenReady && !items.get(SLOT_BASE).isEmpty() && !pouring) {
			if (items.get(SLOT_MOLD).isEmpty()) {
				player.sendOverlayMessage(Component.literal("§c[Foundry] Cannot pour without a mold inserted!"));
				level.playSound(null, worldPosition, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 1.0f, 1.0f);
				return InteractionResult.CONSUME;
			}
			if (hasValidRecipe()) {
				pouring = true;
				pourProgress = 0;
				setChanged();
				player.sendOverlayMessage(Component.literal("§e[Foundry] Pouring molten metal..."));
			} else {
				level.playSound(null, worldPosition, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 1.0f, 1.0f);
				player.sendOverlayMessage(Component.literal("§c[Foundry] Invalid recipe or insufficient heat tier!"));
			}
			return InteractionResult.CONSUME;
		}
		player.sendOverlayMessage(Component.literal("§7[Foundry] Add melt material + fuel to melt, and mold + base item to cast."));
		return InteractionResult.PASS;
	}

	private boolean isBaseItem(ItemStack stack) {
		String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
		return id.contains("sword") || id.contains("trident") || id.contains("piston")
				|| id.contains("pickaxe") || id.contains("shovel") || id.contains("axe") || id.contains("hoe")
				|| id.contains("mace") || id.contains("bone") || id.contains("stick");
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
		if (direction == Direction.DOWN) {
			return new int[]{SLOT_BASE};
		} else if (direction == Direction.UP) {
			return new int[]{SLOT_MATERIAL, SLOT_FUEL};
		} else {
			return new int[]{SLOT_MOLD, SLOT_BASE};
		}
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
		if (slot == SLOT_MATERIAL) return isMaterial(stack) && !moltenReady;
		if (slot == SLOT_FUEL) return isFuel(stack);
		if (slot == SLOT_MOLD) return stack.getItem() == ModItems.WEAPON_MOLD || stack.getItem() == ModItems.MECHANICAL_MOLD || stack.getItem() == ModItems.TOOL_MOLD;
		if (slot == SLOT_BASE) return isBaseItem(stack) && !items.get(SLOT_MOLD).isEmpty();
		return false;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
		if (direction == Direction.DOWN && slot == SLOT_BASE) {
			return readyToExtract;
		}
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
		if (index == SLOT_MOLD) updateMoldType();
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
