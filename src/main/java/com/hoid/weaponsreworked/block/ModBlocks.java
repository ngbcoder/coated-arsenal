package com.hoid.weaponsreworked.block;

import com.hoid.weaponsreworked.CoatedArsenalMod;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.LinkedHashMap;
import java.util.Map;

public class ModBlocks {
	public static final CastingStationBlock CASTING_STATION = new CastingStationBlock(
			BlockBehaviour.Properties.of()
					.setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("casting_station")))
					.strength(3.5f)
					.noOcclusion()
					.lightLevel(state -> state.getValue(CastingStationBlock.LIT) ? 13 : 0)
	);

	// Coated pistons (non-sticky). Push limits per tier.
	public static final CastPistonBlock STONE_CLAD_PISTON = new CastPistonBlock(false, 8, false, BlockBehaviour.Properties.of().strength(1.5f).setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("stone_clad_piston"))));
	public static final CastPistonBlock IRON_COATED_PISTON = new CastPistonBlock(false, 12, false, BlockBehaviour.Properties.of().strength(1.5f).setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("iron_coated_piston"))));
	public static final CastPistonBlock GOLD_GILDED_PISTON = new CastPistonBlock(false, 12, false, BlockBehaviour.Properties.of().strength(1.5f).setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("gold_gilded_piston"))));
	public static final CastPistonBlock DIAMOND_INFUSED_PISTON = new CastPistonBlock(false, 24, false, BlockBehaviour.Properties.of().strength(1.5f).setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("diamond_infused_piston"))));
	public static final CastPistonBlock NETHERITE_FORGED_PISTON = new CastPistonBlock(false, 32, true, BlockBehaviour.Properties.of().strength(1.5f).setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("netherite_forged_piston"))));

	// Sticky variants
	public static final CastPistonBlock STONE_CLAD_STICKY_PISTON = new CastPistonBlock(true, 8, false, BlockBehaviour.Properties.of().strength(1.5f).setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("stone_clad_sticky_piston"))));
	public static final CastPistonBlock IRON_COATED_STICKY_PISTON = new CastPistonBlock(true, 12, false, BlockBehaviour.Properties.of().strength(1.5f).setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("iron_coated_sticky_piston"))));
	public static final CastPistonBlock GOLD_GILDED_STICKY_PISTON = new CastPistonBlock(true, 12, false, BlockBehaviour.Properties.of().strength(1.5f).setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("gold_gilded_sticky_piston"))));
	public static final CastPistonBlock DIAMOND_INFUSED_STICKY_PISTON = new CastPistonBlock(true, 24, false, BlockBehaviour.Properties.of().strength(1.5f).setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("diamond_infused_sticky_piston"))));
	public static final CastPistonBlock NETHERITE_FORGED_STICKY_PISTON = new CastPistonBlock(true, 32, true, BlockBehaviour.Properties.of().strength(1.5f).setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("netherite_forged_sticky_piston"))));

	public static final MelterBlock MELTER = new MelterBlock(BlockBehaviour.Properties.of().strength(3.5f).noOcclusion().setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("melter"))));
	public static final MoldBlock MOLD = new MoldBlock(BlockBehaviour.Properties.of().strength(3.5f).noOcclusion().setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("mold"))));
	public static final PipeBlock PIPE = new PipeBlock(BlockBehaviour.Properties.of().strength(2.0f).noOcclusion().setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("pipe"))));
	public static final ArmorForgeBlock ARMOR_FORGE = new ArmorForgeBlock(BlockBehaviour.Properties.of().strength(3.5f).noOcclusion().setId(ResourceKey.create(Registries.BLOCK, CoatedArsenalMod.id("armor_forge"))));

	public static void initialize() {
		Registry.register(BuiltInRegistries.BLOCK, CoatedArsenalMod.id("casting_station"), CASTING_STATION);
		Registry.register(BuiltInRegistries.ITEM, CoatedArsenalMod.id("casting_station"), new BlockItem(CASTING_STATION, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, CoatedArsenalMod.id("casting_station")))));

		Map<String, CastPistonBlock> pistons = new LinkedHashMap<>();
		pistons.put("stone_clad_piston", STONE_CLAD_PISTON);
		pistons.put("iron_coated_piston", IRON_COATED_PISTON);
		pistons.put("gold_gilded_piston", GOLD_GILDED_PISTON);
		pistons.put("diamond_infused_piston", DIAMOND_INFUSED_PISTON);
		pistons.put("netherite_forged_piston", NETHERITE_FORGED_PISTON);
		pistons.put("stone_clad_sticky_piston", STONE_CLAD_STICKY_PISTON);
		pistons.put("iron_coated_sticky_piston", IRON_COATED_STICKY_PISTON);
		pistons.put("gold_gilded_sticky_piston", GOLD_GILDED_STICKY_PISTON);
		pistons.put("diamond_infused_sticky_piston", DIAMOND_INFUSED_STICKY_PISTON);
		pistons.put("netherite_forged_sticky_piston", NETHERITE_FORGED_STICKY_PISTON);
		for (var e : pistons.entrySet()) {
			Registry.register(BuiltInRegistries.BLOCK, CoatedArsenalMod.id(e.getKey()), e.getValue());
			Registry.register(BuiltInRegistries.ITEM, CoatedArsenalMod.id(e.getKey()), new BlockItem(e.getValue(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, CoatedArsenalMod.id(e.getKey())))));
		}

		for (var e : Map.of("melter", MELTER, "mold", MOLD, "pipe", PIPE, "armor_forge", ARMOR_FORGE).entrySet()) {
			Registry.register(BuiltInRegistries.BLOCK, CoatedArsenalMod.id(e.getKey()), e.getValue());
			Registry.register(BuiltInRegistries.ITEM, CoatedArsenalMod.id(e.getKey()), new BlockItem(e.getValue(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, CoatedArsenalMod.id(e.getKey())))));
		}
	}
}
