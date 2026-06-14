package io.github.erenkang0.housemod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

/**
 * Drives the Builder's Wands via Fabric's interaction events. While the player
 * is holding any {@link WandItem}:
 *
 * <ul>
 *   <li>Left-click a block &mdash; set point A</li>
 *   <li>Right-click a block &mdash; set point B and run that wand's operation</li>
 *   <li>Sneak + left-click &mdash; cycle the build material</li>
 * </ul>
 *
 * <p>Each operation is recorded in {@link HouseHistory}, so {@code /house undo}
 * reverts wand builds too.</p>
 */
public final class WandHandler {
	private static final Map<UUID, WandSession> SESSIONS = new ConcurrentHashMap<>();

	private WandHandler() {
	}

	public static void register() {
		AttackBlockCallback.EVENT.register(
				(player, world, hand, pos, direction) -> onAttack(player, world, hand, pos));
		UseBlockCallback.EVENT.register(
				(player, world, hand, hit) -> onUse(player, world, hand, hit.getBlockPos()));
	}

	private static InteractionResult onAttack(Player player, Level world, InteractionHand hand, BlockPos pos) {
		WandItem wand = wandInHand(player, hand);
		if (wand == null) {
			return InteractionResult.PASS;
		}
		if (world.isClientSide()) {
			return InteractionResult.SUCCESS; // cancel block breaking; the server does the work
		}
		WandSession session = session(player.getUUID());
		if (player.isShiftKeyDown()) {
			session.cycleMaterial();
			actionBar(player, "Material: " + WandBuilder.materialName(session.materialIndex()));
		} else {
			session.setPosA(pos.immutable());
			actionBar(player, wand.mode().displayName + " — point A " + format(pos));
		}
		return InteractionResult.SUCCESS;
	}

	private static InteractionResult onUse(Player player, Level world, InteractionHand hand, BlockPos pos) {
		WandItem wand = wandInHand(player, hand);
		if (wand == null) {
			return InteractionResult.PASS;
		}
		if (world.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		WandSession session = session(player.getUUID());
		session.setPosB(pos.immutable());
		if (session.posA() == null) {
			actionBar(player, "Set point A first (left-click a block).");
			return InteractionResult.SUCCESS;
		}

		ServerLevel level = (ServerLevel) world;
		BuildRecord record = WandBuilder.build(level, session.posA(), session.posB(),
				wand.mode(), session.materialIndex());
		if (record == null) {
			actionBar(player, "Selection too large for " + wand.mode().displayName + ".");
			return InteractionResult.SUCCESS;
		}

		HouseHistory.record(player.getUUID(), record);
		chat(player, "§a" + wand.mode().displayName + " built — " + record.size()
				+ " blocks. Use /house undo to revert.");
		return InteractionResult.SUCCESS;
	}

	private static WandItem wandInHand(Player player, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND) {
			return null;
		}
		return player.getItemInHand(hand).getItem() instanceof WandItem wand ? wand : null;
	}

	private static WandSession session(UUID id) {
		return SESSIONS.computeIfAbsent(id, key -> new WandSession());
	}

	private static void actionBar(Player player, String text) {
		player.displayClientMessage(Component.literal(text), true);
	}

	private static void chat(Player player, String text) {
		player.displayClientMessage(Component.literal(text), false);
	}

	private static String format(BlockPos pos) {
		return "(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")";
	}
}
