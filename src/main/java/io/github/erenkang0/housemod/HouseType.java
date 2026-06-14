package io.github.erenkang0.housemod;

import java.util.Locale;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * The building styles the mod can produce. Each style is a palette of vanilla
 * blocks used for the various parts of the structure (walls, floor, corner
 * pillars, the stair/ridge blocks of the pitched roof, the foundation, and the
 * door).
 */
public enum HouseType {
	WOOD(
			Blocks.OAK_PLANKS, Blocks.OAK_PLANKS, Blocks.OAK_LOG,
			Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_PLANKS, Blocks.COBBLESTONE, Blocks.OAK_DOOR),
	STONE(
			Blocks.STONE_BRICKS, Blocks.STONE, Blocks.CHISELED_STONE_BRICKS,
			Blocks.STONE_BRICK_STAIRS, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.SPRUCE_DOOR),
	BRICK(
			Blocks.BRICKS, Blocks.SMOOTH_STONE, Blocks.BRICKS,
			Blocks.BRICK_STAIRS, Blocks.BRICKS, Blocks.STONE_BRICKS, Blocks.SPRUCE_DOOR),
	SANDSTONE(
			Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.CHISELED_SANDSTONE,
			Blocks.SANDSTONE_STAIRS, Blocks.CUT_SANDSTONE, Blocks.SANDSTONE, Blocks.ACACIA_DOOR);

	/** Block used for the main walls. */
	public final Block wall;
	/** Block used for the floor. */
	public final Block floor;
	/** Block used for the corner pillars. */
	public final Block pillar;
	/** Stair block used for the sloped roof. */
	public final Block roofStairs;
	/** Full block used for the roof ridge and gable fill. */
	public final Block roofRidge;
	/** Block used for the foundation and the doorstep path. */
	public final Block foundation;
	/** Door block placed in the entrance. */
	public final Block door;

	HouseType(Block wall, Block floor, Block pillar, Block roofStairs,
	          Block roofRidge, Block foundation, Block door) {
		this.wall = wall;
		this.floor = floor;
		this.pillar = pillar;
		this.roofStairs = roofStairs;
		this.roofRidge = roofRidge;
		this.foundation = foundation;
		this.door = door;
	}

	public String lowerName() {
		return name().toLowerCase(Locale.ROOT);
	}
}
