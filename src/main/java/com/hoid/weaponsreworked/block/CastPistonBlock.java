package com.hoid.weaponsreworked.block;

import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class CastPistonBlock extends PistonBaseBlock {
	public final int maxPushLimit;
	public final boolean canPushObsidian;

	public CastPistonBlock(boolean isSticky, int maxPushLimit, boolean canPushObsidian, BlockBehaviour.Properties properties) {
		super(isSticky, properties);
		this.maxPushLimit = maxPushLimit;
		this.canPushObsidian = canPushObsidian;
	}
}