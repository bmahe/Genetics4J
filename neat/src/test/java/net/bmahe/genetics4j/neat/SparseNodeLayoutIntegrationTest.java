package net.bmahe.genetics4j.neat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.random.RandomGenerator;


import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.neat.chromosomes.factory.NeatConnectedChromosomeFactory;
import net.bmahe.genetics4j.neat.chromosomes.factory.NeatEmptyChromosomeFactory;
import net.bmahe.genetics4j.neat.spec.NeatChromosomeSpec;
import net.bmahe.genetics4j.neat.spec.NeatNodeLayout;

class SparseNodeLayoutIntegrationTest {

	private static final NeatNodeLayout LAYOUT = NeatNodeLayout
			.explicit(List.of(10, 1_000), List.of(102_000), 1_000_000, 2_000_000);

	@Test
	void factoriesPreserveSparseOrderedIds() {
		final var spec = NeatChromosomeSpec.of(LAYOUT, -1.0f, 1.0f);
		final var connected = new NeatConnectedChromosomeFactory(RandomGenerator.getDefault(), new InnovationManager())
				.generate(spec);
		final var empty = new NeatEmptyChromosomeFactory().generate(spec);

		assertEquals(List.of(10, 1_000), connected.getInputNodeIds());
		assertEquals(List.of(102_000), connected.getOutputNodeIds());
		assertEquals(
				Set.of(new ConnectionPair(10, 102_000), new ConnectionPair(1_000, 102_000)),
					connected.getConnections()
							.stream()
							.map(connection -> new ConnectionPair(connection.fromNodeIndex(), connection.toNodeIndex()))
							.collect(java.util.stream.Collectors.toSet()));
		assertEquals(LAYOUT, empty.getNodeLayout());
		assertEquals(List.of(), empty.getConnections());
	}

	@Test
	void feedForwardAndRecurrentEvaluationSupportSparseIds() {
		final var connections = List
				.of(Connection.of(10, 102_000, 1.0f, true, 0), Connection.of(1_000, 102_000, 1.0f, true, 1));
		final var inputs = Map.of(10, 1.25f, 1_000, 2.75f);

		final var feedForward = new FeedForwardNetwork(Set.copyOf(LAYOUT.inputNodeIds()),
				Set.copyOf(LAYOUT.outputNodeIds()),
				connections,
				value -> value);
		final var recurrent = new RecurrentNetwork(Set.copyOf(LAYOUT.inputNodeIds()),
				Set.copyOf(LAYOUT.outputNodeIds()),
				connections,
				value -> value);

		assertEquals(4.0f, feedForward.compute(inputs).get(102_000));
		assertEquals(4.0f, recurrent.compute(inputs).get(102_000));
	}

	@Test
	void chromosomeRejectsNodesOutsideTheLayoutNamespaces() {
		assertThrows(
				IllegalArgumentException.class,
					() -> new net.bmahe.genetics4j.neat.chromosomes.NeatChromosome(LAYOUT,
							-1.0f,
							1.0f,
							List.of(Connection.of(10, 500_000, 1.0f, true, 0))));
	}
}
