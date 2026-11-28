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
					.lightLevel(state -> state.getValue(CastingStationBlock.LIT) ? 13 : 0)
	);

	public static void initialize() {
		net.minecraft.core.Registry.register(
				BuiltInRegistries.BLOCK,
				CoatedArsenalMod.id("casting_station"),
				CASTING_STATION
		);
		// Block item
		net.minecraft.core.Registry.register(
				BuiltInRegistries.ITEM,
				CoatedArsenalMod.id("casting_station"),
				new BlockItem(CASTING_STATION, new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, CoatedArsenalMod.id("casting_station"))))
		);
	}
}