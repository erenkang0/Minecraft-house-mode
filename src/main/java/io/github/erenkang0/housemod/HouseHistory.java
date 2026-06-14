package io.github.erenkang0.housemod;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps a small, per-player stack of recent {@link BuildRecord}s so that
 * {@code /house undo} can revert the most recent houses a player built.
 */
public final class HouseHistory {
	/** How many builds we remember per player. */
	private static final int MAX_PER_PLAYER = 8;

	private static final Map<UUID, Deque<BuildRecord>> HISTORY = new ConcurrentHashMap<>();

	private HouseHistory() {
	}

	public static void record(UUID player, BuildRecord record) {
		Deque<BuildRecord> stack = HISTORY.computeIfAbsent(player, key -> new ArrayDeque<>());
		stack.addLast(record);
		while (stack.size() > MAX_PER_PLAYER) {
			stack.removeFirst();
		}
	}

	/** Removes and returns the player's most recent build, or {@code null}. */
	public static BuildRecord popLast(UUID player) {
		Deque<BuildRecord> stack = HISTORY.get(player);
		if (stack == null || stack.isEmpty()) {
			return null;
		}
		return stack.removeLast();
	}
}
