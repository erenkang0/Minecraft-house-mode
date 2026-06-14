package io.github.erenkang0.housemod;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * The building styles the mod can produce. Each style is just a palette of
 * vanilla blocks used for the different parts of the structure.
 */
public enum HouseType {
	WOOD(Blocks.OAK_PLANKS, Blocks.OAK_PLANKS, Blocks.OAK_LOG, Blocks.SPRUCE_PLANKS),
	STONE(Blocks.STONE_BRICKS, Blocks.STONE, Blocks.CHISELED_STONE_BRICKS, Blocks.STONE_BRICKS),
	BRICK(Blocks.BRICKS, Blocks.SMOOTH_STONE, Blocks.BRICKS, Blocks.BRICKS);

	/** Block used for the main walls. */
	public final Block wall;
	/** Block used for the floor. */
	public final Block floor;
	/** Block used for the corner pillars. */
	public final Block pillar;
	/** Block used for the (flat) roof. */
	public final Block roof;

	HouseType(Block wall, Block floor, Block pillar, Block roof) {
		this.wall = wall;
		this.floor = floor;
		this.pillar = pillar;
		this.roof = roof;
	}
}
