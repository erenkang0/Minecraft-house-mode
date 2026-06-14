package io.github.erenkang0.housemod;

/**
 * The operation a Builder's Wand performs between its two selected points.
 * Each wand item is bound to exactly one of these.
 */
public enum WandMode {
	FENCE("Fence"),
	BRIDGE("Bridge"),
	WALL("Wall"),
	FLOOR("Floor"),
	ROOM("Room"),
	TOWER("Tower"),
	CLEAR("Clear");

	public final String displayName;

	WandMode(String displayName) {
		this.displayName = displayName;
	}
}
