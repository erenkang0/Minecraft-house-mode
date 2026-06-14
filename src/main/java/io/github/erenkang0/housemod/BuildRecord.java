package io.github.erenkang0.housemod;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * An undoable snapshot of a single house build: every position that changed,
 * together with the block state that was there beforehand.
 */
public final class BuildRecord {
	private final String label;
	private final List<BlockPos> positions;
	private final List<BlockState> previousStates;

	public BuildRecord(String label, List<BlockPos> positions, List<BlockState> previousStates) {
		this.label = label;
		this.positions = positions;
		this.previousStates = previousStates;
	}

	public String label() {
		return label;
	}

	public int size() {
		return positions.size();
	}

	/**
	 * Restores every recorded cell to its previous state. Cells are restored in
	 * reverse order so multi-part blocks come apart cleanly.
	 *
	 * @return the number of cells that were actually changed back
	 */
	public int undo(ServerLevel level) {
		int restored = 0;
		for (int i = positions.size() - 1; i >= 0; i--) {
			if (level.setBlock(positions.get(i), previousStates.get(i), 3)) {
				restored++;
			}
		}
		return restored;
	}
}
