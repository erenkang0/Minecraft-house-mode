package io.github.erenkang0.housemod;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Registers and handles the {@code /house} command.
 *
 * <p>Usage:</p>
 * <pre>
 *   /house                              a default oak house (7x7x5)
 *   /house &lt;wood|stone|brick|sandstone&gt;  that style at the default size
 *   /house &lt;style&gt; &lt;w&gt; &lt;d&gt; &lt;h&gt;           a custom-sized house
 *   /house undo                         revert your most recent house
 *   /house styles                       list the available styles
 * </pre>
 *
 * <p>The command is available to any player. Minecraft 26.1's permissions
 * overhaul removed {@code CommandSourceStack.hasPermission(int)}, so no
 * built-in operator-level gate is applied here; server owners who want to
 * restrict it can do so with a permissions mod such as the Fabric Permissions
 * API.</p>
 */
public final class HouseCommand {
	private static final int DEFAULT_WIDTH = 7;
	private static final int DEFAULT_DEPTH = 7;
	private static final int DEFAULT_HEIGHT = 5;

	private static final int MIN_SIDE = 5;
	private static final int MAX_SIDE = 31;
	private static final int MIN_HEIGHT = 4;
	private static final int MAX_HEIGHT = 12;

	private HouseCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("house")
				.executes(context -> build(context, HouseType.WOOD, DEFAULT_WIDTH, DEFAULT_DEPTH, DEFAULT_HEIGHT));

		for (HouseType type : HouseType.values()) {
			root.then(styleNode(type));
		}
		root.then(Commands.literal("undo").executes(HouseCommand::undo));
		root.then(Commands.literal("styles").executes(HouseCommand::listStyles));
		root.then(Commands.literal("wand").executes(HouseCommand::giveWand));

		dispatcher.register(root);
	}

	private static LiteralArgumentBuilder<CommandSourceStack> styleNode(HouseType type) {
		return Commands.literal(type.lowerName())
				.executes(context -> build(context, type, DEFAULT_WIDTH, DEFAULT_DEPTH, DEFAULT_HEIGHT))
				.then(Commands.argument("width", IntegerArgumentType.integer(MIN_SIDE, MAX_SIDE))
						.then(Commands.argument("depth", IntegerArgumentType.integer(MIN_SIDE, MAX_SIDE))
								.then(Commands.argument("height", IntegerArgumentType.integer(MIN_HEIGHT, MAX_HEIGHT))
										.executes(context -> build(
												context,
												type,
												IntegerArgumentType.getInteger(context, "width"),
												IntegerArgumentType.getInteger(context, "depth"),
												IntegerArgumentType.getInteger(context, "height"))))));
	}

	private static int build(CommandContext<CommandSourceStack> context, HouseType type,
	                         int width, int depth, int height) throws CommandSyntaxException {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = source.getPlayerOrException();
		ServerLevel level = source.getLevel();

		Direction facing = player.getDirection();
		BlockPos origin = player.blockPosition();

		// Odd widths keep the doorway, windows, and roof ridge symmetrical.
		int finalWidth = (width % 2 == 0) ? width + 1 : width;
		String style = type.lowerName();

		BuildRecord record = HouseBuilder.build(level, origin, facing, type, finalWidth, depth, height);
		HouseHistory.record(player.getUUID(), record);

		int placed = record.size();
		source.sendSuccess(() -> Component.literal(
				"Built a " + style + " house (" + finalWidth + "x" + depth + "x" + height + ") — "
						+ placed + " blocks placed. Use /house undo to revert."), true);
		return placed;
	}

	private static int undo(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = source.getPlayerOrException();
		ServerLevel level = source.getLevel();

		BuildRecord record = HouseHistory.popLast(player.getUUID());
		if (record == null) {
			source.sendFailure(Component.literal("You have no houses left to undo."));
			return 0;
		}

		int restored = record.undo(level);
		source.sendSuccess(() -> Component.literal(
				"Reverted your last build (" + record.label() + ") — " + restored + " blocks restored."), true);
		return restored;
	}

	private static int listStyles(CommandContext<CommandSourceStack> context) {
		String styles = Arrays.stream(HouseType.values())
				.map(type -> type.name().toLowerCase(Locale.ROOT))
				.collect(Collectors.joining(", "));
		context.getSource().sendSuccess(
				() -> Component.literal("Available house styles: " + styles), false);
		return HouseType.values().length;
	}

	private static int giveWand(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		ServerPlayer player = context.getSource().getPlayerOrException();
		for (Item wand : ModItems.WANDS) {
			player.getInventory().add(new ItemStack(wand));
		}
		context.getSource().sendSuccess(() -> Component.literal(
				"You received the Builder's Wands (also in the House Mod creative tab). "
						+ "Left-click = point A, right-click = point B + build, "
						+ "sneak+left-click = change material."), false);
		return ModItems.WANDS.size();
	}
}
