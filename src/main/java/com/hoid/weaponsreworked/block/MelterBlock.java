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

	// Find the mold/station block entity reachable through pipes (gravity + routing).
	private BlockEntity findMoldBE(Level level, BlockPos pos) {
		java.util.Set<BlockPos> visited = new java.util.HashSet<>();
		java.util.Queue<BlockPos> queue = new java.util.LinkedList<>();
		queue.add(pos);
		visited.add(pos);
		int guard = 0;
		while (!queue.isEmpty() && guard++ < 64) {
			BlockPos cur = queue.poll();
			for (Direction d : Direction.values()) {
				BlockPos next = cur.relative(d);
				if (visited.contains(next)) continue;
				visited.add(next);
				BlockState st = level.getBlockState(next);
				Block b = st.getBlock();
				if (b instanceof MoldBlock) {
					BlockEntity be = level.getBlockEntity(next);
					if (be != null) return be;
				}
				if (b instanceof com.hoid.weaponsreworked.block.CastingStationBlock) {
					// BE is on the lower half
					BlockPos bePos = (st.getValue(com.hoid.weaponsreworked.block.CastingStationBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)
							? next.below() : next;
					BlockEntity be = level.getBlockEntity(bePos);
					if (be != null) return be;
				}
				if (b instanceof PipeBlock) {
					queue.add(next);
				}
			}
		}
		return null;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
		BlockEntity be = findMoldBE(level, pos);
		if (be instanceof MoldBlockEntity mbe) {
			return mbe.useItemOn(player, hand, stack);
		}
		if (be instanceof com.hoid.weaponsreworked.block.entity.CastingStationBlockEntity csbe) {
			return csbe.useItemOn(player, hand, stack);
		}
		return InteractionResult.PASS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		BlockEntity be = findMoldBE(level, pos);
		if (be instanceof MoldBlockEntity mbe) {
			return mbe.useWithoutItem(player);
		}
		if (be instanceof com.hoid.weaponsreworked.block.entity.CastingStationBlockEntity csbe) {
			return csbe.useWithoutItem(player);
		}
		return InteractionResult.PASS;
	}
}
