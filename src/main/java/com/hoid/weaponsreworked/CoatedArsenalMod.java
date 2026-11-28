package com.hoid.weaponsreworked;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CoatedArsenalMod implements ModInitializer {
	public static final String MOD_ID = "weaponsreworked";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// Proceed with mild caution.

		com.hoid.weaponsreworked.item.ModItems.initialize();
		com.hoid.weaponsreworked.item.ModCreativeTabs.initialize();
		com.hoid.weaponsreworked.recipe.ModRecipes.initialize();
		com.hoid.weaponsreworked.block.ModBlocks.initialize();
		com.hoid.weaponsreworked.block.entity.ModBlockEntities.initialize();
		LOGGER.info("Coated Arsenal initializing!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}