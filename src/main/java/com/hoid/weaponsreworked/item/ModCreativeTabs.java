package com.hoid.weaponsreworked.item;

import com.hoid.weaponsreworked.CoatedArsenalMod;
import com.hoid.weaponsreworked.block.ModBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;

public class ModCreativeTabs {
	public static final CreativeModeTab COATED_ARSENAL_TAB = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
			.title(Component.translatable("itemGroup.weaponsreworked"))
			.icon(() -> new net.minecraft.world.item.ItemStack(ModItems.STONE_CLAD_SWORD))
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
				output.accept(ModItems.WEAPON_MOLD);
				output.accept(ModItems.MECHANICAL_MOLD);
				output.accept(ModBlocks.CASTING_STATION);
				output.accept(ModBlocks.MELTER);
				output.accept(ModBlocks.MOLD);
				output.accept(ModBlocks.PIPE);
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