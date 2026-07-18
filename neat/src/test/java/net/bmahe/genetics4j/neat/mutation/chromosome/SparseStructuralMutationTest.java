package net.bmahe.genetics4j.neat.mutation.chromosome;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.random.RandomGenerator;


import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.neat.Connection;
import net.bmahe.genetics4j.neat.InnovationManager;
import net.bmahe.genetics4j.neat.NodeIdManagerRegistry;
import net.bmahe.genetics4j.neat.chromosomes.NeatChromosome;
import net.bmahe.genetics4j.neat.spec.NeatNodeLayout;
import net.bmahe.genetics4j.neat.spec.mutation.AddConnection;
import net.bmahe.genetics4j.neat.spec.mutation.AddNode;

class SparseStructuralMutationTest {

	private static final NeatNodeLayout LAYOUT = NeatNodeLayout
			.explicit(List.of(10, 1_000), List.of(102_000), 1_000_000, 2_000_000);

	@Test
	void addConnectionSamplesOnlyDeclaredNodes() {
		final var random = mock(RandomGenerator.class);
		when(random.nextInt(3)).thenReturn(1, 2);
		when(random.nextFloat(-1.0f, 1.0f)).thenReturn(0.5f);
		final var chromosome = new NeatChromosome(LAYOUT, -1.0f, 1.0f, List.of());
		final var handler = new NeatChromosomeAddConnection(random, new InnovationManager());

		final var mutated = handler.mutate(AddConnection.of(1.0), chromosome);

		assertEquals(1, mutated.getConnections().size());
		assertEquals(1_000, mutated.getConnections().getFirst().fromNodeIndex());
		assertEquals(102_000, mutated.getConnections().getFirst().toNodeIndex());
		assertEquals(LAYOUT, mutated.getNodeLayout());
	}

	@Test
	void homologousSplitsAcrossChromosomesReuseHiddenNodeId() {
		final var registry = new NodeIdManagerRegistry();
		final var handler = new NeatChromosomeAddNodeMutationHandler(RandomGenerator.getDefault(),
				new InnovationManager(100),
				registry);
		final var ancestralConnection = Connection.of(10, 102_000, 0.75f, true, 42);
		final var first = new NeatChromosome(LAYOUT, -1.0f, 1.0f, List.of(ancestralConnection));
		final var second = new NeatChromosome(LAYOUT, -1.0f, 1.0f, List.of(ancestralConnection));

		final var firstMutation = handler.mutateConnection(AddNode.of(1.0), first, ancestralConnection, 0);
		final var secondMutation = handler.mutateConnection(AddNode.of(1.0), second, ancestralConnection, 0);

		assertEquals(1_000_000, firstMutation.get(1).toNodeIndex());
		assertEquals(firstMutation.get(1).toNodeIndex(), secondMutation.get(1).toNodeIndex());
		assertTrue(LAYOUT.isHidden(firstMutation.get(1).toNodeIndex()));
	}

	@Test
	void addNodeSkipsExistingHiddenIds() {
		final var registry = new NodeIdManagerRegistry();
		final var handler = new NeatChromosomeAddNodeMutationHandler(RandomGenerator.getDefault(),
				new InnovationManager(100),
				registry);
		final var ancestralConnection = Connection.of(10, 102_000, 0.75f, true, 42);
		final var chromosome = new NeatChromosome(LAYOUT,
				-1.0f,
				1.0f,
				List.of(ancestralConnection, Connection.of(10, 1_000_000, 1.0f, true, 43)));

		final var mutation = handler.mutateConnection(AddNode.of(1.0), chromosome, ancestralConnection, 0);

		assertEquals(1_000_001, mutation.get(1).toNodeIndex());
	}
}
