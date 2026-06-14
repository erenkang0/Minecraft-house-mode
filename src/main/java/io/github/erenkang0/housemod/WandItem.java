package io.github.erenkang0.housemod;

import net.minecraft.world.item.Item;

/**
 * A Builder's Wand item. Each instance is bound to a single {@link WandMode};
 * the {@link WandHandler} reads that mode when the wand is used on a block.
 */
public class WandItem extends Item {
	private final WandMode mode;

	public WandItem(Properties properties, WandMode mode) {
		super(properties);
		this.mode = mode;
	}

	public WandMode mode() {
		return mode;
	}
}
