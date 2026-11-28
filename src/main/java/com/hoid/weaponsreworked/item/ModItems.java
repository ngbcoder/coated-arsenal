package com.hoid.weaponsreworked.item;

import com.hoid.weaponsreworked.CoatedArsenalMod;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class ModItems {

	// Custom tool materials mirroring vanilla tiers.
	public static final ToolMaterial STONE_CLAD = new ToolMaterial(
			ToolMaterial.STONE.incorrectBlocksForDrops(),
			131, 4.0f, 1.0f, 5,
			ToolMaterial.STONE.repairItems()
	);
	public static final ToolMaterial IRON_COATED = new ToolMaterial(
			ToolMaterial.IRON.incorrectBlocksForDrops(),
			250, 6.0f, 2.0f, 14,
			ToolMaterial.IRON.repairItems()
	);
	public static final ToolMaterial GOLD_GILDED = new ToolMaterial(
			ToolMaterial.GOLD.incorrectBlocksForDrops(),
			32, 12.0f, 0.0f, 22,
			ToolMaterial.GOLD.repairItems()
	);
	public static final ToolMaterial DIAMOND_INFUSED = new ToolMaterial(
			ToolMaterial.DIAMOND.incorrectBlocksForDrops(),
			1561, 8.0f, 3.0f, 10,
			ToolMaterial.DIAMOND.repairItems()
	);
	public static final ToolMaterial NETHERITE_FORGED = new ToolMaterial(
			ToolMaterial.NETHERITE.incorrectBlocksForDrops(),
			2031, 9.0f, 4.0f, 15,
			ToolMaterial.NETHERITE.repairItems()
	);

	public static ResourceKey<Item> create(String name) {
		return ResourceKey.create(Registries.ITEM, CoatedArsenalMod.id(name));
	}

	public static Item register(ResourceKey<Item> itemKey, java.util.function.Function<Item.Properties, Item> itemFactory, Item.Properties settings) {
		Item item = itemFactory.apply(settings.setId(itemKey));
		Registry.register(BuiltInRegistries.ITEM, itemKey, item);
		return item;
	}

	public static final ResourceKey<Item> STONE_CLAD_SWORD_KEY = create("stone_clad_sword");
	public static final Item STONE_CLAD_SWORD = register(
			STONE_CLAD_SWORD_KEY,
			Item::new,
			new Item.Properties().sword(STONE_CLAD, 3.0f, -2.4f)
	);

	public static final ResourceKey<Item> IRON_COATED_SWORD_KEY = create("iron_coated_sword");
	public static final Item IRON_COATED_SWORD = register(
			IRON_COATED_SWORD_KEY,
			Item::new,
			new Item.Properties().sword(IRON_COATED, 3.0f, -2.4f)
	);

	public static final ResourceKey<Item> GOLD_GILDED_SWORD_KEY = create("gold_gilded_sword");
	public static final Item GOLD_GILDED_SWORD = register(
			GOLD_GILDED_SWORD_KEY,
			Item::new,
			new Item.Properties().sword(GOLD_GILDED, 3.0f, -2.4f)
	);

	public static final ResourceKey<Item> DIAMOND_INFUSED_SWORD_KEY = create("diamond_infused_sword");
	public static final Item DIAMOND_INFUSED_SWORD = register(
			DIAMOND_INFUSED_SWORD_KEY,
			Item::new,
			new Item.Properties().sword(DIAMOND_INFUSED, 3.0f, -2.4f)
	);

	public static final ResourceKey<Item> NETHERITE_FORGED_SWORD_KEY = create("netherite_forged_sword");
	public static final Item NETHERITE_FORGED_SWORD = register(
			NETHERITE_FORGED_SWORD_KEY,
			Item::new,
			new Item.Properties().sword(NETHERITE_FORGED, 3.0f, -2.4f).fireResistant()
	);

	public static void initialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
				.register(entries -> {
					entries.accept(STONE_CLAD_SWORD);
					entries.accept(IRON_COATED_SWORD);
					entries.accept(GOLD_GILDED_SWORD);
					entries.accept(DIAMOND_INFUSED_SWORD);
					entries.accept(NETHERITE_FORGED_SWORD);
				});
	}
}
