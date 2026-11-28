package com.hoid.weaponsreworked.recipe;

import com.hoid.weaponsreworked.CoatedArsenalMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class CoatingRecipe implements Recipe<CoatingRecipeInput> {
	private final Ingredient baseWeapon;
	private final Ingredient meltMaterial;
	private final int minHeat;
	private final ItemStackTemplate result;

	public CoatingRecipe(Ingredient baseWeapon, Ingredient meltMaterial, int minHeat, ItemStackTemplate result) {
		this.baseWeapon = baseWeapon;
		this.meltMaterial = meltMaterial;
		this.minHeat = minHeat;
		this.result = result;
	}

	public Ingredient getBaseWeapon() { return this.baseWeapon; }
	public Ingredient getMeltMaterial() { return this.meltMaterial; }
	public int getMinHeat() { return this.minHeat; }
	public ItemStackTemplate getResult() { return this.result; }

	@Override
	public boolean matches(CoatingRecipeInput input, Level level) {
		return this.baseWeapon.test(input.weapon()) && this.meltMaterial.test(input.material());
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
					Ingredient.CODEC.fieldOf("baseWeapon").forGetter(CoatingRecipe::getBaseWeapon),
					Ingredient.CODEC.fieldOf("meltMaterial").forGetter(CoatingRecipe::getMeltMaterial),
					com.mojang.serialization.Codec.INT.fieldOf("minHeat").forGetter(CoatingRecipe::getMinHeat),
					ItemStackTemplate.CODEC.fieldOf("result").forGetter(CoatingRecipe::getResult)
			).apply(instance, CoatingRecipe::new)
	);

	public static final StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, CoatingRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC,
			CoatingRecipe::getBaseWeapon,
			Ingredient.CONTENTS_STREAM_CODEC,
			CoatingRecipe::getMeltMaterial,
			net.minecraft.network.codec.ByteBufCodecs.INT,
			CoatingRecipe::getMinHeat,
			ItemStackTemplate.STREAM_CODEC,
			CoatingRecipe::getResult,
			CoatingRecipe::new
	);
}