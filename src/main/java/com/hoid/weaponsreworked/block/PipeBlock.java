package com.hoid.weaponsreworked.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class PipeBlock extends Block {
	public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
	public static final BooleanProperty EAST = BlockStateProperties.EAST;
	public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
	public static final BooleanProperty WEST = BlockStateProperties.WEST;
	public static final BooleanProperty UP = BlockStateProperties.UP;
	public static final BooleanProperty DOWN = BlockStateProperties.DOWN;

	public PipeBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false)
				.setValue(WEST, false).setValue(UP, false).setValue(DOWN, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
	}

	private boolean connectsTo(BlockGetter level, BlockPos pos, Direction dir) {
		BlockState st = level.getBlockState(pos.relative(dir));
		Block b = st.getBlock();
		return b instanceof PipeBlock || b instanceof MelterBlock || b instanceof MoldBlock
				|| b instanceof com.hoid.weaponsreworked.block.CastingStationBlock;
	}

	@Override
	public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
		return updateConnections(context.getLevel(), context.getClickedPos(), this.defaultBlockState());
	}

	private BlockState updateConnections(BlockGetter level, BlockPos pos, BlockState state) {
		return state
				.setValue(NORTH, connectsTo(level, pos, Direction.NORTH))
				.setValue(SOUTH, connectsTo(level, pos, Direction.SOUTH))
				.setValue(EAST, connectsTo(level, pos, Direction.EAST))
				.setValue(WEST, connectsTo(level, pos, Direction.WEST))
				.setValue(UP, connectsTo(level, pos, Direction.UP))
				.setValue(DOWN, connectsTo(level, pos, Direction.DOWN));
	}

	@Override
	protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.world.level.ScheduledTickAccess tickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, net.minecraft.util.RandomSource random) {
		boolean conn = neighborState.getBlock() instanceof PipeBlock || neighborState.getBlock() instanceof MelterBlock
				|| neighborState.getBlock() instanceof MoldBlock
				|| neighborState.getBlock() instanceof com.hoid.weaponsreworked.block.CastingStationBlock;
		return state.setValue(propertyFor(direction), conn);
	}

	private BooleanProperty propertyFor(Direction dir) {
		return switch (dir) {
			case NORTH -> NORTH;
			case SOUTH -> SOUTH;
			case EAST -> EAST;
			case WEST -> WEST;
			case UP -> UP;
			case DOWN -> DOWN;
		};
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state) {
		return true;
	}
}
