package io.github.erenkang0.housemod;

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

import java.util.Locale;

/**
 * Registers and handles the {@code /house} command.
 *
 * <p>Usage:</p>
 * <pre>
 *   /house                       a default oak house (7x7x5)
 *   /house &lt;wood|stone|brick&gt;     that style at the default size
 *   /house &lt;style&gt; &lt;w&gt; &lt;d&gt; &lt;h&gt;    a custom-sized house
 * </pre>
 *
 * <p>The command is available to any player. Minecraft 26.1's permissions
 * overhaul removed {@code CommandSourceStack.hasPermission(int)}, so no
 * built-in operator-level gate is applied here; server owners who want to
 * restrict it can do so with a permissions mod such as the Fabric
 * Permissions API.</p>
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

		dispatcher.register(root);
	}

	private static LiteralArgumentBuilder<CommandSourceStack> styleNode(HouseType type) {
		String name = type.name().toLowerCase(Locale.ROOT);
		return Commands.literal(name)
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

		// Odd widths keep the doorway and windows symmetrical.
		int finalWidth = (width % 2 == 0) ? width + 1 : width;
		String style = type.name().toLowerCase(Locale.ROOT);

		int placed = HouseBuilder.build(level, origin, facing, type, finalWidth, depth, height);

		source.sendSuccess(() -> Component.literal(
				"Built a " + style + " house (" + finalWidth + "x" + depth + "x" + height + ") — "
						+ placed + " blocks placed."), true);
		return placed;
	}
}
