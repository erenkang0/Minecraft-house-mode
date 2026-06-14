package io.github.erenkang0.housemod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A thin helper around {@link ServerLevel} that places blocks while recording
 * the previous state of every cell it changes. The recorded history is handed
 * to a {@link BuildRecord} so a build can be reverted later with {@code /house
 * undo}.
 */
public final class StructureWriter {
	/** Vanilla block-update flags: notify neighbours + sync to clients. */
	private static final int FLAGS_FULL = 3;
	/** Sync to clients but skip neighbour/shape updates — used for multi-part
	 *  blocks (doors, beds) and roof stairs so they keep the exact state we set. */
	private static final int FLAGS_QUIET = 2 | 16;

	private final ServerLevel level;
	private final List<BlockPos> positions = new ArrayList<>();
	private final List<BlockState> previous = new ArrayList<>();

	public StructureWriter(ServerLevel level) {
		this.level = level;
	}

	/** Places a block with full neighbour updates (walls, floor, panes, ...). */
	public void set(BlockPos pos, BlockState state) {
		write(pos, state, FLAGS_FULL);
	}

	/** Places a block without neighbour/shape updates (doors, beds, stairs). */
	public void setQuiet(BlockPos pos, BlockState state) {
		write(pos, state, FLAGS_QUIET);
	}

	private void write(BlockPos pos, BlockState state, int flags) {
		BlockPos at = pos.immutable();
		BlockState old = level.getBlockState(at);
		if (old.equals(state)) {
			return; // nothing to change; don't pollute the undo history
		}
		positions.add(at);
		previous.add(old);
		level.setBlock(at, state, flags);
	}

	public int placed() {
		return positions.size();
	}

	/** Snapshots everything written so far into an undoable record. */
	public BuildRecord toRecord(String label) {
		return new BuildRecord(label, positions, previous);
	}
}
