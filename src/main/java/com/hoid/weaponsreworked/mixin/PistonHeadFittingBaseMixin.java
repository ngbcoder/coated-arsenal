package com.hoid.weaponsreworked.mixin;

import com.hoid.weaponsreworked.block.CastPistonBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonHeadBlock.class)
public class PistonHeadFittingBaseMixin {
	@Inject(method = "isFittingBase", at = @At("HEAD"), cancellable = true)
	private void weaponsreworked$isFittingBase(BlockState headState, BlockState baseState, CallbackInfoReturnable<Boolean> cir) {
		if (baseState.getBlock() instanceof CastPistonBlock) {
			boolean extended = baseState.getValue(PistonBaseBlock.EXTENDED);
			Direction baseFacing = baseState.getValue(PistonBaseBlock.FACING);
			Direction headFacing = headState.getValue(PistonHeadBlock.FACING);
			cir.setReturnValue(extended && baseFacing == headFacing);
		}
	}
}