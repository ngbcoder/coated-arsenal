package com.hoid.weaponsreworked.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.hoid.weaponsreworked.block.entity.MoldBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class MelterBlock extends HorizontalDirectionalBlock {

	public MelterBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	// Find the mold block entity below, traversing pipes.
	private BlockEntity findMoldBE(Level level, BlockPos pos) {
		BlockPos cur = pos.below();
		int guard = 0;
		while (guard++ < 16) {
			BlockState st = level.getBlockState(cur);
			if (st.getBlock() instanceof MoldBlock) {
				return level.getBlockEntity(cur);
			}
			if (st.getBlock() instanceof PipeBlock) {
				cur = cur.below();
				continue;
			}
			return null;
		}
		return null;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
		BlockEntity be = findMoldBE(level, pos);
		if (be instanceof MoldBlockEntity mbe) {
			return mbe.useItemOn(player, hand, stack);
		}
		return InteractionResult.PASS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		BlockEntity be = findMoldBE(level, pos);
		if (be instanceof MoldBlockEntity mbe) {
			return mbe.useWithoutItem(player);
		}
		return InteractionResult.PASS;
	}
}
