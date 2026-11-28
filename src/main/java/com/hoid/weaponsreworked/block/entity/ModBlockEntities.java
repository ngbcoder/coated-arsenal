package com.hoid.weaponsreworked.block.entity;

import com.hoid.weaponsreworked.CoatedArsenalMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities {
	public static BlockEntityType<CastingStationBlockEntity> CASTING_STATION;
	public static BlockEntityType<MoldBlockEntity> MOLD;

	public static void initialize() {
		CASTING_STATION = new BlockEntityType<>(CastingStationBlockEntity::new, java.util.Set.of(com.hoid.weaponsreworked.block.ModBlocks.CASTING_STATION));
		net.minecraft.core.Registry.register(
				BuiltInRegistries.BLOCK_ENTITY_TYPE,
				CoatedArsenalMod.id("casting_station"),
				CASTING_STATION
		);
		MOLD = new BlockEntityType<>(MoldBlockEntity::new, java.util.Set.of(com.hoid.weaponsreworked.block.ModBlocks.MOLD));
		net.minecraft.core.Registry.register(
				BuiltInRegistries.BLOCK_ENTITY_TYPE,
				CoatedArsenalMod.id("mold"),
				MOLD
		);
	}
}