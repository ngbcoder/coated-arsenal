package com.hoid.weaponsreworked.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class CastPistonBlock extends PistonBaseBlock {
	public final boolean isStickyVariant;
	public final int maxPushLimit;
	public final boolean canPushObsidian;

	public CastPistonBlock(boolean isSticky, int maxPushLimit, boolean canPushObsidian, BlockBehaviour.Properties properties) {
		super(isSticky, properties);
		this.isStickyVariant = isSticky;
		this.maxPushLimit = maxPushLimit;
		this.canPushObsidian = canPushObsidian;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide()) return InteractionResult.SUCCESS;
		if (this.isStickyVariant) return InteractionResult.PASS;
		Item it = stack.getItem();
		boolean slime = it == Items.SLIME_BALL;
		boolean honey = it == Items.HONEY_BOTTLE;
		if (!slime && !honey) return InteractionResult.PASS;
		// convert to sticky variant
		String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this).getPath();
		if (!id.endsWith("_piston")) return InteractionResult.PASS;
		String stickyId = id.replace("_piston", "_sticky_piston");
		net.minecraft.resources.Identifier stickyKey = net.minecraft.resources.Identifier.fromNamespaceAndPath(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this).getNamespace(), stickyId);
		net.minecraft.world.level.block.Block stickyBlock = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(stickyKey).map(net.minecraft.core.Holder.Reference::value).orElse(null);
		if (stickyBlock == null) return InteractionResult.PASS;
		// preserve facing and extended
		BlockState newState = stickyBlock.defaultBlockState()
				.setValue(PistonBaseBlock.FACING, state.getValue(PistonBaseBlock.FACING))
				.setValue(PistonBaseBlock.EXTENDED, state.getValue(PistonBaseBlock.EXTENDED));
		level.setBlock(pos, newState, 3);
		if (!player.isCreative()) {
			if (slime) stack.shrink(1);
			else if (honey) { stack.shrink(1); player.addItem(new ItemStack(Items.GLASS_BOTTLE)); }
		}
		return InteractionResult.CONSUME;
	}
}