package io.github.erenkang0.housemod;

import net.minecraft.core.BlockPos;

/**
 * Per-player Builder's Wand state: the two selected corners and the index into
 * the shared material palette. The operation itself comes from whichever wand
 * the player is holding.
 */
public final class WandSession {
	private BlockPos posA;
	private BlockPos posB;
	private int materialIndex = 0;

	public BlockPos posA() {
		return posA;
	}

	public BlockPos posB() {
		return posB;
	}

	public void setPosA(BlockPos posA) {
		this.posA = posA;
	}

	public void setPosB(BlockPos posB) {
		this.posB = posB;
	}

	public int materialIndex() {
		return materialIndex;
	}

	public void cycleMaterial() {
		this.materialIndex++;
	}
}
