package com.hoid.weaponsreworked.mixin;

import com.hoid.weaponsreworked.block.CastPistonBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(net.minecraft.world.level.block.piston.PistonStructureResolver.class)
public abstract class PistonPushLimitMixin {
	@Shadow private Level level;
	@Shadow private BlockPos pistonPos;

	private int weaponsreworked$getPushLimit() {
		BlockState state = level.getBlockState(pistonPos);
		if (state.getBlock() instanceof CastPistonBlock cpb) {
			return cpb.maxPushLimit;
		}
		return 12;
	}

	@ModifyConstant(method = "*", constant = @Constant(intValue = 12))
	private int weaponsreworked$modifyPushDepth(int original) {
		return weaponsreworked$getPushLimit();
	}
}