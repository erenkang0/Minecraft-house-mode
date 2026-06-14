package io.github.erenkang0.housemod;

import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Implements the seven Builder's Wand operations. Every operation writes its
 * blocks through a {@link StructureWriter} and returns an undoable
 * {@link BuildRecord} (or {@code null} if the selection is too large).
 */
public final class WandBuilder {
	/** Blocks the wand can cycle through for the fillable modes. */
	private static final Block[] MATERIALS = {
			Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.STONE_BRICKS, Blocks.BRICKS,
			Blocks.SANDSTONE, Blocks.COBBLESTONE, Blocks.GLASS, Blocks.OAK_LOG,
	};

	/** Safety cap so a careless selection can't try to edit the whole world. */
	private static final int MAX_BLOCKS = 20_000;

	private WandBuilder() {
	}

	public static Block material(int index) {
		return MATERIALS[Math.floorMod(index, MATERIALS.length)];
	}

	public static String materialName(int index) {
		return BuiltInRegistries.BLOCK.getKey(material(index)).getPath();
	}

	public static BuildRecord build(ServerLevel level, BlockPos a, BlockPos b, WandMode mode, int materialIndex) {
		if (!withinLimit(mode, a, b)) {
			return null;
		}
		StructureWriter w = new StructureWriter(level);
		Block mat = material(materialIndex);
		switch (mode) {
			case FENCE -> fence(w, a, b);
			case BRIDGE -> bridge(w, a, b, mat);
			case WALL -> wall(w, a, b, mat);
			case FLOOR -> floor(w, a, b, mat);
			case ROOM -> room(w, a, b, mat);
			case TOWER -> tower(w, a, b, mat);
			case CLEAR -> clear(w, a, b);
		}
		return w.toRecord("wand " + mode.displayName.toLowerCase(Locale.ROOT));
	}

	private static boolean withinLimit(WandMode mode, BlockPos a, BlockPos b) {
		long dx = Math.abs(a.getX() - b.getX()) + 1L;
		long dy = Math.abs(a.getY() - b.getY()) + 1L;
		long dz = Math.abs(a.getZ() - b.getZ()) + 1L;
		long estimate = switch (mode) {
			case FENCE, FLOOR -> dx * dz;
			case ROOM, CLEAR -> dx * dy * dz;
			case BRIDGE -> Math.max(dx, dz) * 3L;
			case WALL -> Math.max(dx, dz) * Math.max(dy, 4L);
			case TOWER -> 9L * Math.max(dy, 8L);
		};
		return estimate <= MAX_BLOCKS;
	}

	// --- Modes -------------------------------------------------------------

	/** A fence around the perimeter of the X/Z rectangle, at A's height. */
	private static void fence(StructureWriter w, BlockPos a, BlockPos b) {
		BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
		int minX = Math.min(a.getX(), b.getX());
		int maxX = Math.max(a.getX(), b.getX());
		int minZ = Math.min(a.getZ(), b.getZ());
		int maxZ = Math.max(a.getZ(), b.getZ());
		int y = a.getY();
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				if (x == minX || x == maxX || z == minZ || z == maxZ) {
					w.set(new BlockPos(x, y, z), fence);
				}
			}
		}
	}

	/** A flat, 3-wide walkway with fence railings from A to B. */
	private static void bridge(StructureWriter w, BlockPos a, BlockPos b, Block mat) {
		BlockState deck = mat.defaultBlockState();
		BlockState rail = Blocks.OAK_FENCE.defaultBlockState();
		int y = a.getY();
		boolean xDominant = Math.abs(b.getX() - a.getX()) >= Math.abs(b.getZ() - a.getZ());
		line(a, b, (x, z) -> {
			if (xDominant) {
				w.set(new BlockPos(x, y, z - 1), deck);
				w.set(new BlockPos(x, y, z), deck);
				w.set(new BlockPos(x, y, z + 1), deck);
				w.set(new BlockPos(x, y + 1, z - 1), rail);
				w.set(new BlockPos(x, y + 1, z + 1), rail);
			} else {
				w.set(new BlockPos(x - 1, y, z), deck);
				w.set(new BlockPos(x, y, z), deck);
				w.set(new BlockPos(x + 1, y, z), deck);
				w.set(new BlockPos(x - 1, y + 1, z), rail);
				w.set(new BlockPos(x + 1, y + 1, z), rail);
			}
		});
	}

	/** A vertical wall following the A&rarr;B line. */
	private static void wall(StructureWriter w, BlockPos a, BlockPos b, Block mat) {
		BlockState m = mat.defaultBlockState();
		int baseY = Math.min(a.getY(), b.getY());
		int height = (a.getY() != b.getY()) ? Math.abs(a.getY() - b.getY()) + 1 : 4;
		line(a, b, (x, z) -> {
			for (int dy = 0; dy < height; dy++) {
				w.set(new BlockPos(x, baseY + dy, z), m);
			}
		});
	}

	/** Fills the X/Z rectangle at A's height with the chosen material. */
	private static void floor(StructureWriter w, BlockPos a, BlockPos b, Block mat) {
		BlockState m = mat.defaultBlockState();
		int minX = Math.min(a.getX(), b.getX());
		int maxX = Math.max(a.getX(), b.getX());
		int minZ = Math.min(a.getZ(), b.getZ());
		int maxZ = Math.max(a.getZ(), b.getZ());
		int y = a.getY();
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				w.set(new BlockPos(x, y, z), m);
			}
		}
	}

	/** A hollow cuboid (walls, floor, ceiling) between the two corners. */
	private static void room(StructureWriter w, BlockPos a, BlockPos b, Block mat) {
		BlockState m = mat.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		int minX = Math.min(a.getX(), b.getX());
		int maxX = Math.max(a.getX(), b.getX());
		int minY = Math.min(a.getY(), b.getY());
		int maxY = Math.max(a.getY(), b.getY());
		int minZ = Math.min(a.getZ(), b.getZ());
		int maxZ = Math.max(a.getZ(), b.getZ());
		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				for (int z = minZ; z <= maxZ; z++) {
					boolean shell = x == minX || x == maxX || y == minY || y == maxY || z == minZ || z == maxZ;
					w.set(new BlockPos(x, y, z), shell ? m : air);
				}
			}
		}
	}

	/** A 3x3 hollow watchtower rising from A, capped with a fence rim. */
	private static void tower(StructureWriter w, BlockPos a, BlockPos b, Block mat) {
		BlockState m = mat.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
		int cx = a.getX();
		int cz = a.getZ();
		int baseY = a.getY();
		int height = (b.getY() > a.getY()) ? (b.getY() - a.getY() + 1) : 8;

		for (int dy = 0; dy < height; dy++) {
			int y = baseY + dy;
			for (int x = cx - 1; x <= cx + 1; x++) {
				for (int z = cz - 1; z <= cz + 1; z++) {
					boolean perimeter = x == cx - 1 || x == cx + 1 || z == cz - 1 || z == cz + 1;
					if (dy == 0 || perimeter) {
						w.set(new BlockPos(x, y, z), m);
					} else {
						w.set(new BlockPos(x, y, z), air);
					}
				}
			}
		}
		int topY = baseY + height;
		for (int x = cx - 1; x <= cx + 1; x++) {
			for (int z = cz - 1; z <= cz + 1; z++) {
				if (x == cx - 1 || x == cx + 1 || z == cz - 1 || z == cz + 1) {
					w.set(new BlockPos(x, topY, z), fence);
				}
			}
		}
	}

	/** Sets the whole cuboid between A and B to air. */
	private static void clear(StructureWriter w, BlockPos a, BlockPos b) {
		BlockState air = Blocks.AIR.defaultBlockState();
		int minX = Math.min(a.getX(), b.getX());
		int maxX = Math.max(a.getX(), b.getX());
		int minY = Math.min(a.getY(), b.getY());
		int maxY = Math.max(a.getY(), b.getY());
		int minZ = Math.min(a.getZ(), b.getZ());
		int maxZ = Math.max(a.getZ(), b.getZ());
		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				for (int z = minZ; z <= maxZ; z++) {
					w.set(new BlockPos(x, y, z), air);
				}
			}
		}
	}

	// --- Helpers -----------------------------------------------------------

	@FunctionalInterface
	private interface Column {
		void at(int x, int z);
	}

	/** Walks a straight horizontal line from A to B, calling {@code column} once per step. */
	private static void line(BlockPos a, BlockPos b, Column column) {
		int x0 = a.getX();
		int z0 = a.getZ();
		int dx = b.getX() - x0;
		int dz = b.getZ() - z0;
		int steps = Math.max(Math.abs(dx), Math.abs(dz));
		if (steps == 0) {
			column.at(x0, z0);
			return;
		}
		for (int i = 0; i <= steps; i++) {
			int x = x0 + Math.round((float) dx * i / steps);
			int z = z0 + Math.round((float) dz * i / steps);
			column.at(x, z);
		}
	}
}
