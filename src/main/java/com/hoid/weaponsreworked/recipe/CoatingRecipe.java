package com.hoid.weaponsreworked.recipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class CoatingRecipe implements Recipe<CoatingRecipeInput> {
	private final Ingredient requiredMold;
	private final Ingredient baseItem;
	private final Ingredient moltenMaterial;
	private final int minHeatTier;
	private final ItemStackTemplate result;

	public CoatingRecipe(Ingredient requiredMold, Ingredient baseItem, Ingredient moltenMaterial, int minHeatTier, ItemStackTemplate result) {
		this.requiredMold = requiredMold;
		this.baseItem = baseItem;
		this.moltenMaterial = moltenMaterial;
		this.minHeatTier = minHeatTier;
		this.result = result;
	}

	public Ingredient getRequiredMold() { return this.requiredMold; }
	public Ingredient getBaseItem() { return this.baseItem; }
	public Ingredient getMoltenMaterial() { return this.moltenMaterial; }
	public int getMinHeatTier() { return this.minHeatTier; }
	public int getMinHeat() { return this.minHeatTier; }
	public ItemStackTemplate getResult() { return this.result; }

	@Override
	public boolean matches(CoatingRecipeInput input, Level level) {
		boolean moldOk = this.requiredMold.test(input.mold());
		boolean baseOk = this.baseItem.test(input.baseItem());
		boolean materialOk = this.moltenMaterial.test(input.moltenMaterial());
		return moldOk && baseOk && materialOk;
	}

	@Override
	public ItemStack assemble(CoatingRecipeInput input) {
		return this.result.create();
	}

	@Override
	public boolean isSpecial() { return true; }

	@Override
	public boolean showNotification() { return true; }

	@Override
	public String group() { return "coating"; }

	@Nullable
	@Override
	public RecipeBookCategory recipeBookCategory() { return null; }

	@Override
	public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }

	@Override
	public RecipeSerializer<? extends Recipe<CoatingRecipeInput>> getSerializer() {
		return ModRecipes.COATING_RECIPE_SERIALIZER;
	}

	@Override
	public RecipeType<? extends Recipe<CoatingRecipeInput>> getType() {
		return ModRecipes.COATING_RECIPE_TYPE;
	}

	public static final MapCodec<CoatingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
			instance.group(
					Ingredient.CODEC.fieldOf("required_mold").forGetter(CoatingRecipe::getRequiredMold),
					Ingredient.CODEC.fieldOf("base_item").forGetter(CoatingRecipe::getBaseItem),
					Ingredient.CODEC.fieldOf("molten_material").forGetter(CoatingRecipe::getMoltenMaterial),
					Codec.INT.fieldOf("min_heat_tier").forGetter(CoatingRecipe::getMinHeatTier),
					ItemStackTemplate.CODEC.fieldOf("result").forGetter(CoatingRecipe::getResult)
			).apply(instance, CoatingRecipe::new)
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, CoatingRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC,
			CoatingRecipe::getRequiredMold,
			Ingredient.CONTENTS_STREAM_CODEC,
			CoatingRecipe::getBaseItem,
			Ingredient.CONTENTS_STREAM_CODEC,
			CoatingRecipe::getMoltenMaterial,
			ByteBufCodecs.INT,
			CoatingRecipe::getMinHeatTier,
			ItemStackTemplate.STREAM_CODEC,
			CoatingRecipe::getResult,
			CoatingRecipe::new
	);
}
