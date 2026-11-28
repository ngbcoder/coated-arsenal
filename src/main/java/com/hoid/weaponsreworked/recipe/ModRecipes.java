package com.hoid.weaponsreworked.recipe;

import com.hoid.weaponsreworked.CoatedArsenalMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class ModRecipes {
	public static final RecipeSerializer<CoatingRecipe> COATING_RECIPE_SERIALIZER = Registry.register(
			BuiltInRegistries.RECIPE_SERIALIZER,
			CoatedArsenalMod.id("coating"),
			new RecipeSerializer<>(CoatingRecipe.CODEC, CoatingRecipe.STREAM_CODEC)
	);

	public static final RecipeType<CoatingRecipe> COATING_RECIPE_TYPE = Registry.register(
			BuiltInRegistries.RECIPE_TYPE,
			CoatedArsenalMod.id("coating"),
			new RecipeType<CoatingRecipe>() { }
	);

	public static void initialize() {
		// Recipe types/serializers registered via static fields.
	}
}