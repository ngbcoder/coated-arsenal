package com.hoid.weaponsreworked.block;

import com.hoid.weaponsreworked.block.entity.CastingStationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

public class CastingStationBlock extends HorizontalDirectionalBlock implements EntityBlock {

	public enum MoldType implements net.minecraft.util.StringRepresentable {
		NONE, WEAPON, MECHANICAL;
		@Override
		public String getSerializedName() { return name().toLowerCase(); }
	}

	public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	public static final BooleanProperty POURING = BooleanProperty.create("pouring");
	public static final EnumProperty<MoldType> MOLD_TYPE = EnumProperty.create("mold_type", MoldType.class);

	public CastingStationBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(HALF, DoubleBlockHalf.LOWER)
				.setValue(LIT, false)
				.setValue(POURING, false)
				.setValue(MOLD_TYPE, MoldType.NONE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HALF, LIT, POURING, MOLD_TYPE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockPos pos = context.getClickedPos();
		Level level = context.getLevel();
		if (!level.getBlockState(pos.above()).canBeReplaced(context)) return null;
		return this.defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite())
				.setValue(HALF, DoubleBlockHalf.LOWER)
				.setValue(LIT, false)
				.setValue(POURING, false)
				.setValue(MOLD_TYPE, MoldType.NONE);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		DoubleBlockHalf half = state.getValue(HALF);
		BlockPos otherPos = (half == DoubleBlockHalf.LOWER) ? pos.above() : pos.below();
		BlockState otherState = level.getBlockState(otherPos);
		if (otherState.is(this)) {
			level.setBlock(otherPos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
			return new CastingStationBlockEntity(pos, state);
		}
		return null;
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) return null;
		if (state.getValue(HALF) != DoubleBlockHalf.LOWER) return null;
		return (lvl, p, st, be) -> {
			if (be instanceof CastingStationBlockEntity csbe) csbe.tick();
		};
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
		BlockPos bePos = (state.getValue(HALF) == DoubleBlockHalf.UPPER) ? pos.below() : pos;
		BlockEntity be = level.getBlockEntity(bePos);
		if (be instanceof CastingStationBlockEntity csbe) {
			return csbe.useItemOn(player, hand, stack);
		}
		return InteractionResult.PASS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		BlockPos bePos = (state.getValue(HALF) == DoubleBlockHalf.UPPER) ? pos.below() : pos;
		BlockEntity be = level.getBlockEntity(bePos);
		if (be instanceof CastingStationBlockEntity csbe) {
			return csbe.useWithoutItem(player);
		}
		return InteractionResult.PASS;
	}

	@Override
	public net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
		return net.minecraft.world.level.block.RenderShape.MODEL;
	}
}