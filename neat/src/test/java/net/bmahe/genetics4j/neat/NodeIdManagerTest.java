package net.bmahe.genetics4j.neat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;


import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.neat.spec.NeatNodeLayout;

class NodeIdManagerTest {

	@Test
	void homologousSplitsReuseIdsAndDistinctSplitsDoNot() {
		final var manager = new NodeIdManager(NeatNodeLayout.explicit(List.of(10), List.of(20), 100, 110));

		assertEquals(100, manager.nodeIdForSplit(42));
		assertEquals(100, manager.nodeIdForSplit(42));
		assertNotEquals(manager.nodeIdForSplit(43), manager.nodeIdForSplit(44));
	}

	@Test
	void skipsExistingIdsAndReportsExhaustion() {
		final var manager = new NodeIdManager(NeatNodeLayout.explicit(List.of(10), List.of(20), 100, 102));
		manager.registerExistingNodeIds(List.of(100));

		assertEquals(101, manager.nodeIdForSplit(1));
		assertThrows(IllegalStateException.class, () -> manager.nodeIdForSplit(2));
	}

	@Test
	void splitAllocationIsSafeUnderConcurrency() throws Exception {
		final var manager = new NodeIdManager(NeatNodeLayout.explicit(List.of(10), List.of(20), 100, 1_000));
		final var ids = ConcurrentHashMap.<Integer>newKeySet();

		try (var executor = Executors.newFixedThreadPool(8)) {
			final var tasks = java.util.stream.IntStream.range(0, 100)
					.mapToObj(ignored -> executor.submit(() -> ids.add(manager.nodeIdForSplit(42))))
					.toList();
			for (final var task : tasks) {
				task.get();
			}
		}

		assertEquals(1, ids.size());
	}

	@Test
	void registryUsesSemanticLayoutKeys() {
		final var registry = new NodeIdManagerRegistry();
		final var contiguous = NeatNodeLayout.contiguous(2, 1, 3, 100);
		final var explicit = NeatNodeLayout.explicit(List.of(0, 1), List.of(2), 3, 100);

		assertSame(registry.managerFor(contiguous), registry.managerFor(explicit));
	}
}
