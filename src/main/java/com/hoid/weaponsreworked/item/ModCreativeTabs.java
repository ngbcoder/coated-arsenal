package com.hoid.weaponsreworked.item;

import com.hoid.weaponsreworked.CoatedArsenalMod;
import com.hoid.weaponsreworked.block.ModBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

public class ModCreativeTabs {
	public static final CreativeModeTab COATED_ARSENAL_TAB = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
			.title(Component.translatable("itemGroup.weaponsreworked"))
			.icon(() -> new ItemStack(ModItems.STONE_CLAD_SWORD))
			.displayItems((params, output) -> {
				output.accept(ModItems.STONE_CLAD_SWORD);
				output.accept(ModItems.IRON_COATED_SWORD);
				output.accept(ModItems.GOLD_GILDED_SWORD);
				output.accept(ModItems.DIAMOND_INFUSED_SWORD);
				output.accept(ModItems.NETHERITE_FORGED_SWORD);
				output.accept(ModItems.STONE_CLAD_TRIDENT);
				output.accept(ModItems.IRON_COATED_TRIDENT);
				output.accept(ModItems.GOLD_GILDED_TRIDENT);
				output.accept(ModItems.DIAMOND_INFUSED_TRIDENT);
				output.accept(ModItems.NETHERITE_FORGED_TRIDENT);
				output.accept(ModItems.STONE_CLAD_MACE);
				output.accept(ModItems.IRON_COATED_MACE);
				output.accept(ModItems.GOLD_GILDED_MACE);
				output.accept(ModItems.DIAMOND_INFUSED_MACE);
				output.accept(ModItems.NETHERITE_FORGED_MACE);
				output.accept(ModItems.STONE_CLAD_SPEAR);
				output.accept(ModItems.IRON_COATED_SPEAR);
				output.accept(ModItems.GOLD_GILDED_SPEAR);
				output.accept(ModItems.DIAMOND_INFUSED_SPEAR);
				output.accept(ModItems.NETHERITE_FORGED_SPEAR);
				output.accept(ModItems.STONE_CLAD_DAGGER);
				output.accept(ModItems.IRON_COATED_DAGGER);
				output.accept(ModItems.GOLD_GILDED_DAGGER);
				output.accept(ModItems.DIAMOND_INFUSED_DAGGER);
				output.accept(ModItems.NETHERITE_FORGED_DAGGER);
				output.accept(ModItems.STONE_CLAD_HELMET);
				output.accept(ModItems.IRON_COATED_HELMET);
				output.accept(ModItems.GOLD_GILDED_HELMET);
				output.accept(ModItems.DIAMOND_INFUSED_HELMET);
				output.accept(ModItems.NETHERITE_FORGED_HELMET);
				output.accept(ModItems.STONE_CLAD_CHESTPLATE);
				output.accept(ModItems.IRON_COATED_CHESTPLATE);
				output.accept(ModItems.GOLD_GILDED_CHESTPLATE);
				output.accept(ModItems.DIAMOND_INFUSED_CHESTPLATE);
				output.accept(ModItems.NETHERITE_FORGED_CHESTPLATE);
				output.accept(ModItems.STONE_CLAD_LEGGINGS);
				output.accept(ModItems.IRON_COATED_LEGGINGS);
				output.accept(ModItems.GOLD_GILDED_LEGGINGS);
				output.accept(ModItems.DIAMOND_INFUSED_LEGGINGS);
				output.accept(ModItems.NETHERITE_FORGED_LEGGINGS);
				output.accept(ModItems.STONE_CLAD_BOOTS);
				output.accept(ModItems.IRON_COATED_BOOTS);
				output.accept(ModItems.GOLD_GILDED_BOOTS);
				output.accept(ModItems.DIAMOND_INFUSED_BOOTS);
				output.accept(ModItems.NETHERITE_FORGED_BOOTS);
				output.accept(ModItems.WEAPON_MOLD);
				output.accept(ModItems.MECHANICAL_MOLD);
				output.accept(ModItems.TOOL_MOLD);
				output.accept(ModItems.ARMOR_MOLD);
				output.accept(ModItems.COATED_ARSENAL_GUIDE);
				output.accept(ModBlocks.CASTING_STATION);
				output.accept(ModBlocks.MELTER);
				output.accept(ModBlocks.MOLD);
				output.accept(ModBlocks.PIPE);
				output.accept(ModBlocks.ARMOR_FORGE);
				output.accept(ModBlocks.STONE_CLAD_PISTON);
				output.accept(ModBlocks.IRON_COATED_PISTON);
				output.accept(ModBlocks.GOLD_GILDED_PISTON);
				output.accept(ModBlocks.DIAMOND_INFUSED_PISTON);
				output.accept(ModBlocks.NETHERITE_FORGED_PISTON);
				output.accept(ModBlocks.STONE_CLAD_STICKY_PISTON);
				output.accept(ModBlocks.IRON_COATED_STICKY_PISTON);
				output.accept(ModBlocks.GOLD_GILDED_STICKY_PISTON);
				output.accept(ModBlocks.DIAMOND_INFUSED_STICKY_PISTON);
				output.accept(ModBlocks.NETHERITE_FORGED_STICKY_PISTON);
			})
			.build();

	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CoatedArsenalMod.id("coated_arsenal"), COATED_ARSENAL_TAB);
	}
}
