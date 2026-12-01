package com.hoid.weaponsreworked.item;

import com.hoid.weaponsreworked.CoatedArsenalMod;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TridentItem;

import java.util.function.Function;

public class ModItems {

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

	public static Item register(ResourceKey<Item> itemKey, Function<Item.Properties, Item> itemFactory, Item.Properties settings) {
		Item item = itemFactory.apply(settings.setId(itemKey));
		Registry.register(BuiltInRegistries.ITEM, itemKey, item);
		return item;
	}

	// Swords
	public static final Item STONE_CLAD_SWORD = register(create("stone_clad_sword"), Item::new, new Item.Properties().sword(STONE_CLAD, 3.0f, -2.4f));
	public static final Item IRON_COATED_SWORD = register(create("iron_coated_sword"), Item::new, new Item.Properties().sword(IRON_COATED, 3.0f, -2.4f));
	public static final Item GOLD_GILDED_SWORD = register(create("gold_gilded_sword"), Item::new, new Item.Properties().sword(GOLD_GILDED, 3.0f, -2.4f));
	public static final Item DIAMOND_INFUSED_SWORD = register(create("diamond_infused_sword"), Item::new, new Item.Properties().sword(DIAMOND_INFUSED, 3.0f, -2.4f));
	public static final Item NETHERITE_FORGED_SWORD = register(create("netherite_forged_sword"), Item::new, new Item.Properties().sword(NETHERITE_FORGED, 3.0f, -2.4f).fireResistant());

	// Tridents
	public static final Item STONE_CLAD_TRIDENT = register(create("stone_clad_trident"), TridentItem::new, new Item.Properties().durability(250));
	public static final Item IRON_COATED_TRIDENT = register(create("iron_coated_trident"), TridentItem::new, new Item.Properties().durability(250));
	public static final Item GOLD_GILDED_TRIDENT = register(create("gold_gilded_trident"), TridentItem::new, new Item.Properties().durability(250));
	public static final Item DIAMOND_INFUSED_TRIDENT = register(create("diamond_infused_trident"), TridentItem::new, new Item.Properties().durability(250));
	public static final Item NETHERITE_FORGED_TRIDENT = register(create("netherite_forged_trident"), TridentItem::new, new Item.Properties().durability(250).fireResistant());

	// Maces
	public static final Item STONE_CLAD_MACE = register(create("stone_clad_mace"), MaceItem::new, new Item.Properties().durability(250));
	public static final Item IRON_COATED_MACE = register(create("iron_coated_mace"), MaceItem::new, new Item.Properties().durability(500));
	public static final Item GOLD_GILDED_MACE = register(create("gold_gilded_mace"), MaceItem::new, new Item.Properties().durability(100));
	public static final Item DIAMOND_INFUSED_MACE = register(create("diamond_infused_mace"), MaceItem::new, new Item.Properties().durability(1561));
	public static final Item NETHERITE_FORGED_MACE = register(create("netherite_forged_mace"), MaceItem::new, new Item.Properties().durability(2031).fireResistant());

	// Spears
	public static final Item STONE_CLAD_SPEAR = register(create("stone_clad_spear"), TridentItem::new, new Item.Properties().durability(250));
	public static final Item IRON_COATED_SPEAR = register(create("iron_coated_spear"), TridentItem::new, new Item.Properties().durability(300));
	public static final Item GOLD_GILDED_SPEAR = register(create("gold_gilded_spear"), TridentItem::new, new Item.Properties().durability(120));
	public static final Item DIAMOND_INFUSED_SPEAR = register(create("diamond_infused_spear"), TridentItem::new, new Item.Properties().durability(1200));
	public static final Item NETHERITE_FORGED_SPEAR = register(create("netherite_forged_spear"), TridentItem::new, new Item.Properties().durability(1600).fireResistant());

	// Daggers
	public static final Item STONE_CLAD_DAGGER = register(create("stone_clad_dagger"), Item::new, new Item.Properties().sword(STONE_CLAD, 1.5f, -1.8f));
	public static final Item IRON_COATED_DAGGER = register(create("iron_coated_dagger"), Item::new, new Item.Properties().sword(IRON_COATED, 2.0f, -1.8f));
	public static final Item GOLD_GILDED_DAGGER = register(create("gold_gilded_dagger"), Item::new, new Item.Properties().sword(GOLD_GILDED, 1.5f, -1.6f));
	public static final Item DIAMOND_INFUSED_DAGGER = register(create("diamond_infused_dagger"), Item::new, new Item.Properties().sword(DIAMOND_INFUSED, 2.5f, -1.8f));
	public static final Item NETHERITE_FORGED_DAGGER = register(create("netherite_forged_dagger"), Item::new, new Item.Properties().sword(NETHERITE_FORGED, 3.0f, -1.8f).fireResistant());

	// Pickaxes
	public static final Item STONE_CLAD_PICKAXE = register(create("stone_clad_pickaxe"), Item::new, new Item.Properties().pickaxe(STONE_CLAD, 1.0f, -2.8f));
	public static final Item IRON_COATED_PICKAXE = register(create("iron_coated_pickaxe"), Item::new, new Item.Properties().pickaxe(IRON_COATED, 1.0f, -2.8f));
	public static final Item GOLD_GILDED_PICKAXE = register(create("gold_gilded_pickaxe"), Item::new, new Item.Properties().pickaxe(GOLD_GILDED, 1.0f, -2.8f));
	public static final Item DIAMOND_INFUSED_PICKAXE = register(create("diamond_infused_pickaxe"), Item::new, new Item.Properties().pickaxe(DIAMOND_INFUSED, 1.0f, -2.8f));
	public static final Item NETHERITE_FORGED_PICKAXE = register(create("netherite_forged_pickaxe"), Item::new, new Item.Properties().pickaxe(NETHERITE_FORGED, 1.0f, -2.8f).fireResistant());

	// Shovels
	public static final Item STONE_CLAD_SHOVEL = register(create("stone_clad_shovel"), Item::new, new Item.Properties().shovel(STONE_CLAD, 1.5f, -3.0f));
	public static final Item IRON_COATED_SHOVEL = register(create("iron_coated_shovel"), Item::new, new Item.Properties().shovel(IRON_COATED, 1.5f, -3.0f));
	public static final Item GOLD_GILDED_SHOVEL = register(create("gold_gilded_shovel"), Item::new, new Item.Properties().shovel(GOLD_GILDED, 1.5f, -3.0f));
	public static final Item DIAMOND_INFUSED_SHOVEL = register(create("diamond_infused_shovel"), Item::new, new Item.Properties().shovel(DIAMOND_INFUSED, 1.5f, -3.0f));
	public static final Item NETHERITE_FORGED_SHOVEL = register(create("netherite_forged_shovel"), Item::new, new Item.Properties().shovel(NETHERITE_FORGED, 1.5f, -3.0f).fireResistant());

	// Axes
	public static final Item STONE_CLAD_AXE = register(create("stone_clad_axe"), Item::new, new Item.Properties().axe(STONE_CLAD, 7.0f, -3.2f));
	public static final Item IRON_COATED_AXE = register(create("iron_coated_axe"), Item::new, new Item.Properties().axe(IRON_COATED, 6.0f, -3.1f));
	public static final Item GOLD_GILDED_AXE = register(create("gold_gilded_axe"), Item::new, new Item.Properties().axe(GOLD_GILDED, 6.0f, -3.0f));
	public static final Item DIAMOND_INFUSED_AXE = register(create("diamond_infused_axe"), Item::new, new Item.Properties().axe(DIAMOND_INFUSED, 5.0f, -3.0f));
	public static final Item NETHERITE_FORGED_AXE = register(create("netherite_forged_axe"), Item::new, new Item.Properties().axe(NETHERITE_FORGED, 5.0f, -3.0f).fireResistant());

	// Hoes
	public static final Item STONE_CLAD_HOE = register(create("stone_clad_hoe"), Item::new, new Item.Properties().hoe(STONE_CLAD, -1.0f, -2.0f));
	public static final Item IRON_COATED_HOE = register(create("iron_coated_hoe"), Item::new, new Item.Properties().hoe(IRON_COATED, -2.0f, -1.0f));
	public static final Item GOLD_GILDED_HOE = register(create("gold_gilded_hoe"), Item::new, new Item.Properties().hoe(GOLD_GILDED, 0.0f, -3.0f));
	public static final Item DIAMOND_INFUSED_HOE = register(create("diamond_infused_hoe"), Item::new, new Item.Properties().hoe(DIAMOND_INFUSED, 0.0f, 0.0f));
	public static final Item NETHERITE_FORGED_HOE = register(create("netherite_forged_hoe"), Item::new, new Item.Properties().hoe(NETHERITE_FORGED, 0.0f, 0.0f).fireResistant());

	// Armor
	public static final Item STONE_CLAD_HELMET = register(create("stone_clad_helmet"), Item::new, new Item.Properties().durability(165));
	public static final Item STONE_CLAD_CHESTPLATE = register(create("stone_clad_chestplate"), Item::new, new Item.Properties().durability(240));
	public static final Item STONE_CLAD_LEGGINGS = register(create("stone_clad_leggings"), Item::new, new Item.Properties().durability(225));
	public static final Item STONE_CLAD_BOOTS = register(create("stone_clad_boots"), Item::new, new Item.Properties().durability(195));

	public static final Item IRON_COATED_HELMET = register(create("iron_coated_helmet"), Item::new, new Item.Properties().durability(165));
	public static final Item IRON_COATED_CHESTPLATE = register(create("iron_coated_chestplate"), Item::new, new Item.Properties().durability(240));
	public static final Item IRON_COATED_LEGGINGS = register(create("iron_coated_leggings"), Item::new, new Item.Properties().durability(225));
	public static final Item IRON_COATED_BOOTS = register(create("iron_coated_boots"), Item::new, new Item.Properties().durability(195));

	public static final Item GOLD_GILDED_HELMET = register(create("gold_gilded_helmet"), Item::new, new Item.Properties().durability(77));
	public static final Item GOLD_GILDED_CHESTPLATE = register(create("gold_gilded_chestplate"), Item::new, new Item.Properties().durability(112));
	public static final Item GOLD_GILDED_LEGGINGS = register(create("gold_gilded_leggings"), Item::new, new Item.Properties().durability(105));
	public static final Item GOLD_GILDED_BOOTS = register(create("gold_gilded_boots"), Item::new, new Item.Properties().durability(91));

	public static final Item DIAMOND_INFUSED_HELMET = register(create("diamond_infused_helmet"), Item::new, new Item.Properties().durability(363));
	public static final Item DIAMOND_INFUSED_CHESTPLATE = register(create("diamond_infused_chestplate"), Item::new, new Item.Properties().durability(528));
	public static final Item DIAMOND_INFUSED_LEGGINGS = register(create("diamond_infused_leggings"), Item::new, new Item.Properties().durability(495));
	public static final Item DIAMOND_INFUSED_BOOTS = register(create("diamond_infused_boots"), Item::new, new Item.Properties().durability(429));

	public static final Item NETHERITE_FORGED_HELMET = register(create("netherite_forged_helmet"), Item::new, new Item.Properties().durability(407).fireResistant());
	public static final Item NETHERITE_FORGED_CHESTPLATE = register(create("netherite_forged_chestplate"), Item::new, new Item.Properties().durability(592).fireResistant());
	public static final Item NETHERITE_FORGED_LEGGINGS = register(create("netherite_forged_leggings"), Item::new, new Item.Properties().durability(555).fireResistant());
	public static final Item NETHERITE_FORGED_BOOTS = register(create("netherite_forged_boots"), Item::new, new Item.Properties().durability(481).fireResistant());

	// Molds & Guide
	public static final Item WEAPON_MOLD = register(create("weapon_mold"), Item::new, new Item.Properties());
	public static final Item MECHANICAL_MOLD = register(create("mechanical_mold"), Item::new, new Item.Properties());
	public static final Item TOOL_MOLD = register(create("tool_mold"), Item::new, new Item.Properties());
	public static final Item ARMOR_MOLD = register(create("armor_mold"), Item::new, new Item.Properties());
	public static final Item COATED_ARSENAL_GUIDE = register(create("coated_arsenal_guide"), CoatedArsenalGuideItem::new, new Item.Properties().stacksTo(1));

	public static void initialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
				.register(entries -> {
					entries.accept(STONE_CLAD_SWORD);
					entries.accept(IRON_COATED_SWORD);
					entries.accept(GOLD_GILDED_SWORD);
					entries.accept(DIAMOND_INFUSED_SWORD);
					entries.accept(NETHERITE_FORGED_SWORD);
					entries.accept(STONE_CLAD_TRIDENT);
					entries.accept(IRON_COATED_TRIDENT);
					entries.accept(GOLD_GILDED_TRIDENT);
					entries.accept(DIAMOND_INFUSED_TRIDENT);
					entries.accept(NETHERITE_FORGED_TRIDENT);
					entries.accept(STONE_CLAD_MACE);
					entries.accept(IRON_COATED_MACE);
					entries.accept(GOLD_GILDED_MACE);
					entries.accept(DIAMOND_INFUSED_MACE);
					entries.accept(NETHERITE_FORGED_MACE);
					entries.accept(STONE_CLAD_SPEAR);
					entries.accept(IRON_COATED_SPEAR);
					entries.accept(GOLD_GILDED_SPEAR);
					entries.accept(DIAMOND_INFUSED_SPEAR);
					entries.accept(NETHERITE_FORGED_SPEAR);
					entries.accept(STONE_CLAD_DAGGER);
					entries.accept(IRON_COATED_DAGGER);
					entries.accept(GOLD_GILDED_DAGGER);
					entries.accept(DIAMOND_INFUSED_DAGGER);
					entries.accept(NETHERITE_FORGED_DAGGER);
					entries.accept(STONE_CLAD_HELMET);
					entries.accept(IRON_COATED_HELMET);
					entries.accept(GOLD_GILDED_HELMET);
					entries.accept(DIAMOND_INFUSED_HELMET);
					entries.accept(NETHERITE_FORGED_HELMET);
					entries.accept(STONE_CLAD_CHESTPLATE);
					entries.accept(IRON_COATED_CHESTPLATE);
					entries.accept(GOLD_GILDED_CHESTPLATE);
					entries.accept(DIAMOND_INFUSED_CHESTPLATE);
					entries.accept(NETHERITE_FORGED_CHESTPLATE);
					entries.accept(STONE_CLAD_LEGGINGS);
					entries.accept(IRON_COATED_LEGGINGS);
					entries.accept(GOLD_GILDED_LEGGINGS);
					entries.accept(DIAMOND_INFUSED_LEGGINGS);
					entries.accept(NETHERITE_FORGED_LEGGINGS);
					entries.accept(STONE_CLAD_BOOTS);
					entries.accept(IRON_COATED_BOOTS);
					entries.accept(GOLD_GILDED_BOOTS);
					entries.accept(DIAMOND_INFUSED_BOOTS);
					entries.accept(NETHERITE_FORGED_BOOTS);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(entries -> {
					entries.accept(STONE_CLAD_PICKAXE);
					entries.accept(IRON_COATED_PICKAXE);
					entries.accept(GOLD_GILDED_PICKAXE);
					entries.accept(DIAMOND_INFUSED_PICKAXE);
					entries.accept(NETHERITE_FORGED_PICKAXE);
					entries.accept(STONE_CLAD_SHOVEL);
					entries.accept(IRON_COATED_SHOVEL);
					entries.accept(GOLD_GILDED_SHOVEL);
					entries.accept(DIAMOND_INFUSED_SHOVEL);
					entries.accept(NETHERITE_FORGED_SHOVEL);
					entries.accept(STONE_CLAD_AXE);
					entries.accept(IRON_COATED_AXE);
					entries.accept(GOLD_GILDED_AXE);
					entries.accept(DIAMOND_INFUSED_AXE);
					entries.accept(NETHERITE_FORGED_AXE);
					entries.accept(STONE_CLAD_HOE);
					entries.accept(IRON_COATED_HOE);
					entries.accept(GOLD_GILDED_HOE);
					entries.accept(DIAMOND_INFUSED_HOE);
					entries.accept(NETHERITE_FORGED_HOE);
					entries.accept(COATED_ARSENAL_GUIDE);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
				.register(entries -> {
					entries.accept(WEAPON_MOLD);
					entries.accept(MECHANICAL_MOLD);
					entries.accept(TOOL_MOLD);
					entries.accept(ARMOR_MOLD);
					entries.accept(COATED_ARSENAL_GUIDE);
				});
	}
}
