package com.hoid.weaponsreworked.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

public class MoldBlock extends HorizontalDirectionalBlock implements EntityBlock {

	public enum MoldType implements net.minecraft.util.StringRepresentable {
		NONE, WEAPON, MECHANICAL;
		@Override
		public String getSerializedName() { return name().toLowerCase(); }
	}

	public static final EnumProperty<MoldType> MOLD_TYPE = EnumProperty.create("mold_type", MoldType.class);
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	public static final BooleanProperty POURING = BooleanProperty.create("pouring");

	public MoldBlock(Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(MOLD_TYPE, MoldType.NONE)
				.setValue(LIT, false)
				.setValue(POURING, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, MOLD_TYPE, LIT, POURING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new com.hoid.weaponsreworked.block.entity.MoldBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) return null;
		return (lvl, p, st, be) -> {
			if (be instanceof com.hoid.weaponsreworked.block.entity.MoldBlockEntity mbe) mbe.tick();
		};
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
		BlockEntity be = level.getBlockEntity(pos);
		if (be instanceof com.hoid.weaponsreworked.block.entity.MoldBlockEntity mbe) {
			return mbe.useItemOn(player, hand, stack);
		}
		return InteractionResult.PASS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		BlockEntity be = level.getBlockEntity(pos);
		if (be instanceof com.hoid.weaponsreworked.block.entity.MoldBlockEntity mbe) {
			return mbe.useWithoutItem(player);
		}
		return InteractionResult.PASS;
	}

	// (MoldType implements StringRepresentable above)
}
