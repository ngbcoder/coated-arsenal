package com.hoid.weaponsreworked.block;

import com.hoid.weaponsreworked.CoatedArsenalMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModBlocks {
	public static final CastingStationBlock CASTING_STATION = new CastingStationBlock(
			BlockBehaviour.Properties.of()
					.setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("casting_station")))
					.strength(3.5f)
					.noOcclusion()
					.lightLevel(state -> state.getValue(CastingStationBlock.LIT) ? 13 : 0)
	);

	// Coated pistons (non-sticky). Push limits per tier.
	public static final CastPistonBlock STONE_CLAD_PISTON = new CastPistonBlock(false, 8, false, BlockBehaviour.Properties.of().strength(1.5f).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("stone_clad_piston"))));
	public static final CastPistonBlock IRON_COATED_PISTON = new CastPistonBlock(false, 12, false, BlockBehaviour.Properties.of().strength(1.5f).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("iron_coated_piston"))));
	public static final CastPistonBlock GOLD_GILDED_PISTON = new CastPistonBlock(false, 12, false, BlockBehaviour.Properties.of().strength(1.5f).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("gold_gilded_piston"))));
	public static final CastPistonBlock DIAMOND_INFUSED_PISTON = new CastPistonBlock(false, 24, false, BlockBehaviour.Properties.of().strength(1.5f).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("diamond_infused_piston"))));
	public static final CastPistonBlock NETHERITE_FORGED_PISTON = new CastPistonBlock(false, 32, true, BlockBehaviour.Properties.of().strength(1.5f).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("netherite_forged_piston"))));

	// Sticky variants
	public static final CastPistonBlock STONE_CLAD_STICKY_PISTON = new CastPistonBlock(true, 8, false, BlockBehaviour.Properties.of().strength(1.5f).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("stone_clad_sticky_piston"))));
	public static final CastPistonBlock IRON_COATED_STICKY_PISTON = new CastPistonBlock(true, 12, false, BlockBehaviour.Properties.of().strength(1.5f).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("iron_coated_sticky_piston"))));
	public static final CastPistonBlock GOLD_GILDED_STICKY_PISTON = new CastPistonBlock(true, 12, false, BlockBehaviour.Properties.of().strength(1.5f).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("gold_gilded_sticky_piston"))));
	public static final CastPistonBlock DIAMOND_INFUSED_STICKY_PISTON = new CastPistonBlock(true, 24, false, BlockBehaviour.Properties.of().strength(1.5f).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("diamond_infused_sticky_piston"))));
	public static final CastPistonBlock NETHERITE_FORGED_STICKY_PISTON = new CastPistonBlock(true, 32, true, BlockBehaviour.Properties.of().strength(1.5f).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("netherite_forged_sticky_piston"))));

	public static final MelterBlock MELTER = new MelterBlock(BlockBehaviour.Properties.of().strength(3.5f).noOcclusion().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("melter"))));
	public static final MoldBlock MOLD = new MoldBlock(BlockBehaviour.Properties.of().strength(3.5f).noOcclusion().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("mold"))));
	public static final PipeBlock PIPE = new PipeBlock(BlockBehaviour.Properties.of().strength(2.0f).noOcclusion().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, com.hoid.weaponsreworked.CoatedArsenalMod.id("pipe"))));

	public static void initialize() {
		net.minecraft.core.Registry.register(BuiltInRegistries.BLOCK, CoatedArsenalMod.id("casting_station"), CASTING_STATION);
		net.minecraft.core.Registry.register(BuiltInRegistries.ITEM, CoatedArsenalMod.id("casting_station"), new BlockItem(CASTING_STATION, new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, CoatedArsenalMod.id("casting_station")))));

		java.util.Map<String, CastPistonBlock> pistons = new java.util.LinkedHashMap<>();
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
			net.minecraft.core.Registry.register(BuiltInRegistries.BLOCK, CoatedArsenalMod.id(e.getKey()), e.getValue());
			net.minecraft.core.Registry.register(BuiltInRegistries.ITEM, CoatedArsenalMod.id(e.getKey()), new BlockItem(e.getValue(), new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, CoatedArsenalMod.id(e.getKey())))));
		}

		// New pipe-based casting system
		for (var e : java.util.Map.of("melter", MELTER, "mold", MOLD, "pipe", PIPE).entrySet()) {
			net.minecraft.core.Registry.register(BuiltInRegistries.BLOCK, CoatedArsenalMod.id(e.getKey()), e.getValue());
			net.minecraft.core.Registry.register(BuiltInRegistries.ITEM, CoatedArsenalMod.id(e.getKey()), new BlockItem(e.getValue(), new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, CoatedArsenalMod.id(e.getKey())))));
		}
	}
}