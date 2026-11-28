package com.hoid.weaponsreworked.block.entity;

import com.hoid.weaponsreworked.block.CastingStationBlock;
import com.hoid.weaponsreworked.recipe.CoatingRecipe;
import com.hoid.weaponsreworked.recipe.CoatingRecipeInput;
import com.hoid.weaponsreworked.recipe.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CastingStationBlockEntity extends BlockEntity implements Container {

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

	private static final int MELT_TIME = 60;
	private static final int POUR_TIME = 40;

	public CastingStationBlockEntity(BlockPos pos, BlockState state) {
		super(com.hoid.weaponsreworked.block.entity.ModBlockEntities.CASTING_STATION, pos, state);
	}

	private void updateMoldType() {
		if (level == null) return;
		BlockState state = getBlockState();
		CastingStationBlock.MoldType mt = CastingStationBlock.MoldType.NONE;
		if (!items.get(SLOT_MOLD).isEmpty()) {
			Item m = items.get(SLOT_MOLD).getItem();
			if (m == com.hoid.weaponsreworked.item.ModItems.WEAPON_MOLD) mt = CastingStationBlock.MoldType.WEAPON;
			else if (m == com.hoid.weaponsreworked.item.ModItems.MECHANICAL_MOLD) mt = CastingStationBlock.MoldType.MECHANICAL;
		}
		if (state.getValue(CastingStationBlock.MOLD_TYPE) != mt) {
			level.setBlock(worldPosition, state.setValue(CastingStationBlock.MOLD_TYPE, mt), 3);
		}
	}

	public void tick() {
		if (level == null || level.isClientSide()) return;
		updateMoldType();
		BlockState state = getBlockState();
		boolean lit = false;
		if (!moltenReady) {
			if (!items.get(SLOT_MATERIAL).isEmpty() && !items.get(SLOT_FUEL).isEmpty()) {
				meltProgress++;
				lit = true;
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
				if (pourProgress >= POUR_TIME) {
					finishPour();
					pouring = false;
					pourProgress = 0;
				}
			}
		}
		// update LIT property
		if (state.getValue(CastingStationBlock.LIT) != lit) {
			level.setBlock(worldPosition, state.setValue(CastingStationBlock.LIT, lit), 3);
		}
		// update POURING property
		BlockState s2 = level.getBlockState(worldPosition);
		if (s2.getValue(CastingStationBlock.POURING) != pouring) {
			level.setBlock(worldPosition, s2.setValue(CastingStationBlock.POURING, pouring), 3);
		}
		setChanged();
	}

	private void finishPour() {
		if (level == null || level.getServer() == null) return;
		ItemStack base = items.get(SLOT_BASE);
		if (base.isEmpty()) { moltenReady = false; moltenMaterial = ItemStack.EMPTY; return; }
		var rm = level.getServer().getRecipeManager();
		var opt = rm.getRecipeFor(ModRecipes.COATING_RECIPE_TYPE, new CoatingRecipeInput(base, moltenMaterial), level);
		if (opt.isPresent()) {
			CoatingRecipe recipe = (CoatingRecipe) opt.get().value();
			if (moltenHeat >= recipe.getMinHeat()) {
				ItemStack result = recipe.assemble(new CoatingRecipeInput(base, moltenMaterial));
				// copy components from base
				result.set(net.minecraft.core.component.DataComponents.ENCHANTMENTS, base.get(net.minecraft.core.component.DataComponents.ENCHANTMENTS));
				result.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, base.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME));
				result.setDamageValue(base.getDamageValue());
				items.set(SLOT_BASE, result);
				readyToExtract = true;
			}
		}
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
		// insert mold
		if (stack.getItem() == com.hoid.weaponsreworked.item.ModItems.WEAPON_MOLD || stack.getItem() == com.hoid.weaponsreworked.item.ModItems.MECHANICAL_MOLD) {
			if (items.get(SLOT_MOLD).isEmpty()) {
				items.set(SLOT_MOLD, stack.split(1));
				updateMoldType();
				setChanged();
				return InteractionResult.CONSUME;
			}
		}
		// insert base item (swords/tridents)
		if (isBaseItem(stack) && items.get(SLOT_BASE).isEmpty() && !items.get(SLOT_MOLD).isEmpty()) {
			items.set(SLOT_BASE, stack.split(1));
			setChanged();
			return InteractionResult.CONSUME;
		}
		// fuel
		if (isFuel(stack) && items.get(SLOT_FUEL).isEmpty()) {
			items.set(SLOT_FUEL, stack.split(1));
			setChanged();
			return InteractionResult.CONSUME;
		}
		// material
		if (isMaterial(stack) && items.get(SLOT_MATERIAL).isEmpty() && !moltenReady) {
			items.set(SLOT_MATERIAL, stack.split(1));
			setChanged();
			return InteractionResult.CONSUME;
		}
		return InteractionResult.PASS;
	}

	public InteractionResult useWithoutItem(Player player) {
		if (level == null || level.isClientSide()) return InteractionResult.SUCCESS;
		// extract
		if (readyToExtract && !items.get(SLOT_BASE).isEmpty()) {
			ItemStack res = items.get(SLOT_BASE);
			items.set(SLOT_BASE, ItemStack.EMPTY);
			readyToExtract = false;
			if (!player.getInventory().add(res)) player.drop(res, false, net.minecraft.util.Prediction.SERVER_ONLY);
			setChanged();
			return InteractionResult.CONSUME;
		}
		// pour trigger
		if (moltenReady && !items.get(SLOT_BASE).isEmpty() && !pouring) {
			pouring = true;
			pourProgress = 0;
			setChanged();
			return InteractionResult.CONSUME;
		}
		// remove mold on empty hand? keep mold
		return InteractionResult.PASS;
	}

	private boolean isBaseItem(ItemStack stack) {
		String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
		return id.contains("sword") || id.contains("trident") || id.contains("piston");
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

	// Container
	@Override
	public int getContainerSize() { return items.size(); }
	@Override
	public boolean isEmpty() { for (ItemStack s : items) if (!s.isEmpty()) return false; return true; }
	@Override
	public ItemStack getItem(int index) { return items.get(index); }
	@Override
	public ItemStack removeItem(int index, int count) { ItemStack r = ContainerHelper.removeItem(items, index, count); if (!r.isEmpty()) setChanged(); return r; }
	@Override
	public ItemStack removeItemNoUpdate(int index) { return ContainerHelper.takeItem(items, index); }
	@Override
	public void setItem(int index, ItemStack stack) { items.set(index, stack); setChanged(); }
	@Override
	public boolean stillValid(Player player) { return Container.stillValidBlockEntity(this, player); }
	@Override
	public void clearContent() { items.clear(); }

	@Override
	protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt("meltProgress", meltProgress);
		output.putInt("pourProgress", pourProgress);
		output.putBoolean("moltenReady", moltenReady);
		output.putInt("moltenHeat", moltenHeat);
		output.putBoolean("pouring", pouring);
		output.putBoolean("readyToExtract", readyToExtract);
		// save moltenMaterial as item id + count
		if (!moltenMaterial.isEmpty()) {
			output.putString("moltenMaterial", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(moltenMaterial.getItem()).toString());
		}
	}

	@Override
	protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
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
			Item it = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.Identifier.parse(mm)).map(net.minecraft.core.Holder.Reference::value).orElse(Items.AIR);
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