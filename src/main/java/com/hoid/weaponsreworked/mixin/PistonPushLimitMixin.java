package com.hoid.weaponsreworked.mixin;

import com.hoid.weaponsreworked.block.CastPistonBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PistonStructureResolver.class)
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

	@Redirect(
			method = "addBlockLine",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/block/piston/PistonBaseBlock;isPushable(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;ZLnet/minecraft/core/Direction;)Z"
			)
	)
	private boolean weaponsreworked$allowObsidianPush(BlockState state, Level level, BlockPos pos, Direction direction, boolean allowDestroyable, Direction connectionDirection) {
		boolean vanillaPushable = PistonBaseBlock.isPushable(state, level, pos, direction, allowDestroyable, connectionDirection);
		if (vanillaPushable) return true;

		BlockState pistonState = this.level.getBlockState(this.pistonPos);
		if (pistonState.getBlock() instanceof CastPistonBlock cpb && cpb.canPushObsidian) {
			if (state.is(Blocks.OBSIDIAN) || state.is(Blocks.CRYING_OBSIDIAN) || state.is(Blocks.RESPAWN_ANCHOR)) {
				return true;
			}
		}
		return false;
	}
}
