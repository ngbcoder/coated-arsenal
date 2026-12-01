package com.hoid.weaponsreworked.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record CoatingRecipeInput(ItemStack mold, ItemStack baseItem, ItemStack moltenMaterial) implements RecipeInput {
	@Override
	public ItemStack getItem(int index) {
		return switch (index) {
			case 0 -> this.mold;
			case 1 -> this.baseItem;
			case 2 -> this.moltenMaterial;
			default -> ItemStack.EMPTY;
		};
	}

	@Override
	public int size() {
		return 3;
	}
}
