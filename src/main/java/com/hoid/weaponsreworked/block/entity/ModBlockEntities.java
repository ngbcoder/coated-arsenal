package com.hoid.weaponsreworked.block.entity;

import com.hoid.weaponsreworked.CoatedArsenalMod;
import com.hoid.weaponsreworked.block.ModBlocks;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Set;

public class ModBlockEntities {
	public static BlockEntityType<CastingStationBlockEntity> CASTING_STATION;
	public static BlockEntityType<MoldBlockEntity> MOLD;
	public static BlockEntityType<MelterBlockEntity> MELTER;
	public static BlockEntityType<ArmorForgeBlockEntity> ARMOR_FORGE;

	public static void initialize() {
		CASTING_STATION = new BlockEntityType<>(CastingStationBlockEntity::new, Set.of(ModBlocks.CASTING_STATION));
		Registry.register(
				BuiltInRegistries.BLOCK_ENTITY_TYPE,
				CoatedArsenalMod.id("casting_station"),
				CASTING_STATION
		);
		MOLD = new BlockEntityType<>(MoldBlockEntity::new, Set.of(ModBlocks.MOLD));
		Registry.register(
				BuiltInRegistries.BLOCK_ENTITY_TYPE,
				CoatedArsenalMod.id("mold"),
				MOLD
		);
		MELTER = new BlockEntityType<>(MelterBlockEntity::new, Set.of(ModBlocks.MELTER));
		Registry.register(
				BuiltInRegistries.BLOCK_ENTITY_TYPE,
				CoatedArsenalMod.id("melter"),
				MELTER
		);
		ARMOR_FORGE = new BlockEntityType<>(ArmorForgeBlockEntity::new, Set.of(ModBlocks.ARMOR_FORGE));
		Registry.register(
				BuiltInRegistries.BLOCK_ENTITY_TYPE,
				CoatedArsenalMod.id("armor_forge"),
				ARMOR_FORGE
		);
	}
}
