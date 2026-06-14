package io.github.erenkang0.housemod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Places the blocks that make up a house.
 *
 * <p>Everything is expressed in a coordinate frame relative to the player:
 * {@code forward} is the way the player is looking, {@code sideways} runs
 * clockwise from forward, and {@code up} is vertical. This keeps the house
 * facing the player no matter which direction they are turned.</p>
 */
public final class HouseBuilder {
	/** How many blocks in front of the player the near wall starts. */
	private static final int GAP = 2;

	private HouseBuilder() {
	}

	/**
	 * Builds a house and returns the number of blocks that were changed.
	 *
	 * @param level     the world to build in
	 * @param playerPos the position of the player issuing the command
	 * @param facing    the horizontal direction the player is looking
	 * @param type      the building style / material palette
	 * @param width     interior + wall width (left-to-right)
	 * @param depth     how far the house extends away from the player
	 * @param height    wall height (the roof sits one block above this)
	 */
	public static int build(ServerLevel level, BlockPos playerPos, Direction facing,
	                        HouseType type, int width, int depth, int height) {
		Direction right = facing.getClockWise();
		int half = (width - 1) / 2;

		BlockState wall = type.wall.defaultBlockState();
		BlockState floor = type.floor.defaultBlockState();
		BlockState pillar = type.pillar.defaultBlockState();
		BlockState roof = type.roof.defaultBlockState();
		BlockState glass = Blocks.GLASS_PANE.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();

		int placed = 0;

		for (int f = 0; f < depth; f++) {
			for (int r = -half; r <= half; r++) {
				boolean edgeF = (f == 0 || f == depth - 1);
				boolean edgeR = (r == -half || r == half);
				boolean perimeter = edgeF || edgeR;
				boolean corner = edgeF && edgeR;

				// Floor below and flat roof on top.
				placed += set(level, pos(playerPos, facing, right, f, r, 0), floor);
				placed += set(level, pos(playerPos, facing, right, f, r, height), roof);

				for (int y = 1; y < height; y++) {
					BlockPos p = pos(playerPos, facing, right, f, r, y);
					if (corner) {
						placed += set(level, p, pillar);
					} else if (perimeter) {
						if (isDoorway(f, r, y)) {
							placed += set(level, p, air);
						} else if (isWindow(f, r, y, depth, half)) {
							placed += set(level, p, glass);
						} else {
							placed += set(level, p, wall);
						}
					} else {
						// Hollow out the interior, in case we built into a hill.
						placed += set(level, p, air);
					}
				}
			}
		}

		placed += furnish(level, playerPos, facing, right, depth, half);
		return placed;
	}

	/** A two-block-tall opening in the centre of the front wall. */
	private static boolean isDoorway(int f, int r, int y) {
		return f == 0 && r == 0 && (y == 1 || y == 2);
	}

	/** Glass panes punched into the side and back walls at head height. */
	private static boolean isWindow(int f, int r, int y, int depth, int half) {
		if (y != 2) {
			return false;
		}
		if (f == 0) {
			return false; // front wall is reserved for the doorway
		}
		if (r == -half || r == half) {
			return f % 2 == 1; // side walls, every other column
		}
		if (f == depth - 1) {
			return r % 2 == 0; // back wall, every other column
		}
		return false;
	}

	/** Adds torches for light plus a little starter furniture. */
	private static int furnish(ServerLevel level, BlockPos playerPos, Direction facing,
	                           Direction right, int depth, int half) {
		int placed = 0;

		// Torches just inside the doorway.
		placed += set(level, pos(playerPos, facing, right, 1, -half + 1, 1), Blocks.TORCH.defaultBlockState());
		placed += set(level, pos(playerPos, facing, right, 1, half - 1, 1), Blocks.TORCH.defaultBlockState());

		// Starter furniture along the back wall.
		int back = depth - 2;
		placed += set(level, pos(playerPos, facing, right, back, -half + 1, 1), Blocks.CHEST.defaultBlockState());
		placed += set(level, pos(playerPos, facing, right, back, 0, 1), Blocks.CRAFTING_TABLE.defaultBlockState());
		placed += set(level, pos(playerPos, facing, right, back, half - 1, 1), Blocks.FURNACE.defaultBlockState());
		return placed;
	}

	/** Translates a player-relative coordinate into an absolute world position. */
	private static BlockPos pos(BlockPos playerPos, Direction facing, Direction right,
	                            int forward, int sideways, int up) {
		return playerPos.relative(facing, GAP + forward).relative(right, sideways).above(up);
	}

	private static int set(ServerLevel level, BlockPos pos, BlockState state) {
		return level.setBlockAndUpdate(pos, state) ? 1 : 0;
	}
}
