package io.github.erenkang0.housemod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;

/**
 * Places the blocks that make up a house and returns an undoable
 * {@link BuildRecord}.
 *
 * <p>Everything is expressed in a coordinate frame relative to the player:
 * {@code forward} is the way the player is looking, {@code sideways} runs
 * clockwise from forward (so negative is to the player's left), and {@code up}
 * is vertical. The house is therefore always built facing the player.</p>
 */
public final class HouseBuilder {
	/** How many blocks in front of the player the near wall starts. */
	static final int GAP = 2;

	private HouseBuilder() {
	}

	/**
	 * @param width  left-to-right size (forced odd by the caller for symmetry)
	 * @param depth  how far the house extends away from the player
	 * @param height wall height; the pitched roof is added on top
	 */
	public static BuildRecord build(ServerLevel level, BlockPos playerPos, Direction facing,
	                                HouseType type, int width, int depth, int height) {
		Frame frame = new Frame(playerPos, facing, facing.getClockWise());
		int half = (width - 1) / 2;
		StructureWriter writer = new StructureWriter(level);

		foundationAndFloor(writer, frame, type, depth, half);
		walls(writer, frame, type, depth, height, half);
		roof(writer, frame, type, depth, height, half);
		porch(writer, frame, type);
		door(writer, frame, type);
		furnish(writer, frame, depth, half);
		lights(writer, frame, half);

		return writer.toRecord(type.lowerName() + " house " + width + "x" + depth + "x" + height);
	}

	private static void foundationAndFloor(StructureWriter w, Frame frame, HouseType type,
	                                       int depth, int half) {
		BlockState floor = type.floor.defaultBlockState();
		BlockState foundation = type.foundation.defaultBlockState();
		for (int f = 0; f < depth; f++) {
			for (int r = -half; r <= half; r++) {
				w.set(frame.pos(f, r, 0), floor);
				w.set(frame.pos(f, r, -1), foundation);
			}
		}
	}

	private static void walls(StructureWriter w, Frame frame, HouseType type,
	                          int depth, int height, int half) {
		BlockState wall = type.wall.defaultBlockState();
		BlockState pillar = type.pillar.defaultBlockState();
		BlockState glass = Blocks.GLASS_PANE.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();

		for (int f = 0; f < depth; f++) {
			for (int r = -half; r <= half; r++) {
				boolean edgeF = (f == 0 || f == depth - 1);
				boolean edgeR = (r == -half || r == half);
				boolean corner = edgeF && edgeR;
				boolean perimeter = edgeF || edgeR;

				for (int y = 1; y <= height; y++) {
					BlockPos p = frame.pos(f, r, y);
					if (corner) {
						w.set(p, pillar);
					} else if (perimeter) {
						if (isDoorway(f, r, y)) {
							w.set(p, air);
						} else if (isWindow(f, r, y, depth, half)) {
							w.set(p, glass);
						} else {
							w.set(p, wall);
						}
					} else {
						w.set(p, air); // hollow out the interior
					}
				}
			}
		}
	}

	/** A two-block-tall opening in the centre of the front wall. */
	private static boolean isDoorway(int f, int r, int y) {
		return f == 0 && r == 0 && (y == 1 || y == 2);
	}

	/** Glass panes punched into the side and back walls at head height. */
	private static boolean isWindow(int f, int r, int y, int depth, int half) {
		if (y != 2 || f == 0) {
			return false;
		}
		if (r == -half || r == half) {
			return f % 2 == 1; // side walls, every other column
		}
		if (f == depth - 1) {
			return r % 2 == 0; // back wall, every other column
		}
		return false;
	}

	/**
	 * A gabled roof: stairs rise from both long sides up to a ridge running
	 * front-to-back, the two end walls are filled in to close the gables, and
	 * the eaves overhang the front and back by one block.
	 */
	private static void roof(StructureWriter w, Frame frame, HouseType type,
	                         int depth, int height, int half) {
		BlockState ridge = type.roofRidge.defaultBlockState();
		BlockState gableFill = type.wall.defaultBlockState();
		Direction right = frame.right();

		// Stairs ascend toward the ridge, so they face inward.
		BlockState negSlope = type.roofStairs.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING, right)
				.setValue(BlockStateProperties.HALF, Half.BOTTOM);
		BlockState posSlope = type.roofStairs.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING, right.getOpposite())
				.setValue(BlockStateProperties.HALF, Half.BOTTOM);

		int eaveY = height; // first roof row sits at the top of the walls
		for (int k = 0; k <= half; k++) {
			int y = eaveY + k;
			int rNeg = -half + k;
			int rPos = half - k;
			for (int f = -1; f <= depth; f++) { // overhang front and back
				if (rNeg == rPos) {
					w.set(frame.pos(f, 0, y), ridge); // the ridge line
				} else {
					w.setQuiet(frame.pos(f, rNeg, y), negSlope);
					w.setQuiet(frame.pos(f, rPos, y), posSlope);
				}
			}
		}

		// Fill the triangular gap in the two end walls.
		for (int f : new int[] {0, depth - 1}) {
			for (int k = 1; k < half; k++) {
				int y = eaveY + k;
				for (int r = -half + k + 1; r <= half - k - 1; r++) {
					w.set(frame.pos(f, r, y), gableFill);
				}
			}
		}
	}

	/** A short path and a cleared opening just outside the door. */
	private static void porch(StructureWriter w, Frame frame, HouseType type) {
		BlockState path = type.foundation.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		w.set(frame.pos(-1, 0, 0), path);
		w.set(frame.pos(-2, 0, 0), path);
		w.set(frame.pos(-1, 0, 1), air);
		w.set(frame.pos(-1, 0, 2), air);
	}

	/** Places both halves of the entrance door, facing outward. */
	private static void door(StructureWriter w, Frame frame, HouseType type) {
		BlockState lower = type.door.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING, frame.facing().getOpposite())
				.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
		BlockState upper = lower.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
		w.setQuiet(frame.pos(0, 0, 1), lower);
		w.setQuiet(frame.pos(0, 0, 2), upper);
	}

	/** Adds a bed and some starter utility blocks along the back of the house. */
	private static void furnish(StructureWriter w, Frame frame, int depth, int half) {
		if (depth < 5 || half < 2) {
			return; // too small to furnish tidily
		}
		int back = depth - 2;
		int back2 = depth - 3;

		BlockState bedFoot = Blocks.RED_BED.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING, frame.right())
				.setValue(BlockStateProperties.BED_PART, BedPart.FOOT);
		BlockState bedHead = bedFoot.setValue(BlockStateProperties.BED_PART, BedPart.HEAD);
		w.setQuiet(frame.pos(back, -half + 1, 1), bedFoot);
		w.setQuiet(frame.pos(back, -half + 2, 1), bedHead);

		w.set(frame.pos(back, half - 1, 1), Blocks.CHEST.defaultBlockState());
		w.set(frame.pos(back2, -half + 1, 1), Blocks.BOOKSHELF.defaultBlockState());
		w.set(frame.pos(back2, -half + 1, 2), Blocks.BOOKSHELF.defaultBlockState());
		w.set(frame.pos(back2, 0, 1), Blocks.FURNACE.defaultBlockState());
		w.set(frame.pos(back2, half - 1, 1), Blocks.CRAFTING_TABLE.defaultBlockState());
	}

	/** Two lanterns just inside the entrance. */
	private static void lights(StructureWriter w, Frame frame, int half) {
		BlockState lantern = Blocks.LANTERN.defaultBlockState();
		w.set(frame.pos(1, -half + 1, 1), lantern);
		w.set(frame.pos(1, half - 1, 1), lantern);
	}

	/**
	 * Maps player-relative coordinates to world positions.
	 *
	 * @param base   the player's position
	 * @param facing the player's horizontal look direction (= forward)
	 * @param right  clockwise from forward (= the positive sideways direction)
	 */
	private record Frame(BlockPos base, Direction facing, Direction right) {
		BlockPos pos(int forward, int sideways, int up) {
			return base.relative(facing, GAP + forward).relative(right, sideways).above(up);
		}
	}
}
