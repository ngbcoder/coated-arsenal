package com.hoid.weaponsreworked.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class CoatedArsenalGuideItem extends Item {
	public CoatedArsenalGuideItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0f, 1.0f);
		if (!level.isClientSide()) {
			player.sendSystemMessage(Component.literal("§6=== Coated Arsenal Guide ==="));
			player.sendSystemMessage(Component.literal("§b1. Molds: §7Craft Weapon, Tool, or Mechanical molds."));
			player.sendSystemMessage(Component.literal("§b2. Melter & Pipes: §7Place a Melter, connect Pipes, and attach a Mold block at the end."));
			player.sendSystemMessage(Component.literal("§b3. Melting: §7Right-click the Melter with Fuel (Coal/Blaze/Lava) and Raw Materials (Stone, Iron, Gold, Diamond, Netherite)."));
			player.sendSystemMessage(Component.literal("§b4. Casting: §7Insert your Mold and Base Item (Sword/Pickaxe/Piston) into the Mold block. When molten liquid arrives, right-click to pour!"));
			player.sendSystemMessage(Component.literal("§b5. Extraction: §7Wait for the hardening sound and smoke, then right-click to extract your enchanted, durable coated item."));
			player.sendSystemMessage(Component.literal("§b6. Automation: §7Hoppers can feed top/sides and extract from the bottom."));
		}
		return InteractionResult.SUCCESS;
	}
}
