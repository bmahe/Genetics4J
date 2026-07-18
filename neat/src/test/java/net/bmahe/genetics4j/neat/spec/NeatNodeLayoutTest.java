package net.bmahe.genetics4j.neat.spec;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;


import org.junit.jupiter.api.Test;

class NeatNodeLayoutTest {

	@Test
	void contiguousLayoutPreservesTraditionalIds() {
		final var layout = NeatNodeLayout.contiguous(3, 2);

		assertEquals(List.of(0, 1, 2), layout.inputNodeIds());
		assertEquals(List.of(3, 4), layout.outputNodeIds());
		assertEquals(5, layout.hiddenNodeIdStartInclusive());
		assertEquals(NeatNodeLayout.MAX_NODE_ID_EXCLUSIVE, layout.hiddenNodeIdEndExclusive());
	}

	@Test
	void explicitLayoutPreservesDeclarationOrder() {
		final var layout = NeatNodeLayout.explicit(List.of(10, 1_000, 1_001), List.of(102_000), 1_000_000, 2_000_000);

		assertEquals(List.of(10, 1_000, 1_001), layout.inputNodeIds());
		assertEquals(List.of(102_000), layout.outputNodeIds());
		assertTrue(layout.isInput(1_000));
		assertTrue(layout.isOutput(102_000));
		assertFalse(layout.isExternal(999));
	}

	@Test
	void rejectsInvalidExternalIdsAndRanges() {
		assertThrows(IllegalArgumentException.class, () -> NeatNodeLayout.explicit(List.of(), List.of(2), 10, 20));
		assertThrows(IllegalArgumentException.class, () -> NeatNodeLayout.explicit(List.of(1, 1), List.of(2), 10, 20));
		assertThrows(IllegalArgumentException.class, () -> NeatNodeLayout.explicit(List.of(1), List.of(2, 2), 10, 20));
		assertThrows(IllegalArgumentException.class, () -> NeatNodeLayout.explicit(List.of(1), List.of(1), 10, 20));
		assertThrows(IllegalArgumentException.class, () -> NeatNodeLayout.explicit(List.of(-1), List.of(2), 10, 20));
		assertThrows(IllegalArgumentException.class, () -> NeatNodeLayout.explicit(List.of(10), List.of(2), 10, 20));
		assertThrows(IllegalArgumentException.class, () -> NeatNodeLayout.explicit(List.of(1), List.of(2), 20, 20));
		assertThrows(
				IllegalArgumentException.class,
					() -> NeatNodeLayout.explicit(List.of(1), List.of(2), 10, NeatNodeLayout.MAX_NODE_ID_EXCLUSIVE + 1));
	}

	@Test
	void compatibilityIsSemanticAcrossImplementations() {
		final var contiguous = NeatNodeLayout.contiguous(2, 1, 3, 100);
		final var explicit = NeatNodeLayout.explicit(List.of(0, 1), List.of(2), 3, 100);

		assertTrue(contiguous.isCompatibleWith(explicit));
		assertTrue(explicit.isCompatibleWith(contiguous));
	}
}
