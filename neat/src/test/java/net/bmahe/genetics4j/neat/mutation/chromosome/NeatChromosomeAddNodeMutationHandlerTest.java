package net.bmahe.genetics4j.neat.mutation.chromosome;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.random.RandomGenerator;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.neat.Connection;
import net.bmahe.genetics4j.neat.InnovationManager;
import net.bmahe.genetics4j.neat.chromosomes.NeatChromosome;
import net.bmahe.genetics4j.neat.spec.mutation.AddNode;

public class NeatChromosomeAddNodeMutationHandlerTest {

	@Test
	public void constructor() {

		final RandomGenerator randomGenerator = RandomGenerator.getDefault();
		final InnovationManager innovationManager = new InnovationManager();

		assertThrows(NullPointerException.class, () -> new NeatChromosomeAddNodeMutationHandler(null, null));
		assertThrows(NullPointerException.class, () -> new NeatChromosomeAddNodeMutationHandler(randomGenerator, null));
		assertThrows(NullPointerException.class, () -> new NeatChromosomeAddNodeMutationHandler(null, innovationManager));
	}

	@Test
	public void mutateConnection() {

		final List<Connection> originalConnections = List.of(
				Connection.of(0, 5, 0.5f, true, 0),
					Connection.of(5, 6, 1.5f, true, 1),
					Connection.of(6, 7, 2.5f, true, 2),
					Connection.of(7, 8, 3.5f, true, 3),
					Connection.of(8, 3, 4.5f, true, 4));
		final int maxOriginalInnovation = originalConnections.stream().mapToInt(Connection::innovation).max().getAsInt();

		final RandomGenerator randomGenerator = RandomGenerator.getDefault();
		final InnovationManager innovationManager = new InnovationManager(maxOriginalInnovation + 1);

		final var neatChromosomeAddNodeMutationHandler = new NeatChromosomeAddNodeMutationHandler(randomGenerator,
				innovationManager);

		final NeatChromosome originalNeatChromosome = new NeatChromosome(3, 2, -10, 10, originalConnections);
		final int toMutateIndex = 2;
		final Connection toMutateConnection = originalConnections.get(toMutateIndex);

		final List<Connection> mutatedConnections = neatChromosomeAddNodeMutationHandler
				.mutateConnection(AddNode.of(0.2), originalNeatChromosome, toMutateConnection, toMutateIndex);
		assertNotNull(mutatedConnections);
		assertEquals(3, mutatedConnections.size());
		assertEquals(toMutateConnection.fromNodeIndex(), mutatedConnections.getFirst().fromNodeIndex());
		assertEquals(toMutateConnection.toNodeIndex(), mutatedConnections.getFirst().toNodeIndex());
		assertEquals(toMutateConnection.innovation(), mutatedConnections.getFirst().innovation());
		assertEquals(toMutateConnection.weight(), mutatedConnections.getFirst().weight(), 0.0001f);
		assertEquals(false, mutatedConnections.getFirst().isEnabled());

		final int expectedNewNodeValue = originalConnections.stream()
				.mapToInt(connection -> Math.max(connection.fromNodeIndex(), connection.toNodeIndex()))
				.max()
				.getAsInt() + 1;

		assertTrue(
				mutatedConnections.stream()
						.filter(connection -> connection.isEnabled())
						.filter(connection -> connection.fromNodeIndex() == toMutateConnection.fromNodeIndex())
						.filter(connection -> expectedNewNodeValue == connection.toNodeIndex())
						.count() == 1);
		assertTrue(
				mutatedConnections.stream()
						.filter(connection -> connection.isEnabled())
						.filter(connection -> connection.toNodeIndex() == toMutateConnection.toNodeIndex())
						.filter(connection -> expectedNewNodeValue == connection.fromNodeIndex())
						.count() == 1);

		assertEquals(maxOriginalInnovation + 1, mutatedConnections.get(1).innovation());

		assertEquals(maxOriginalInnovation + 2, mutatedConnections.get(2).innovation());

		assertEquals(
				toMutateConnection.weight(),
					mutatedConnections.stream()
							.filter(connection -> connection.isEnabled())
							.mapToDouble(Connection::weight)
							.reduce(1.0, (acc, weight) -> acc * weight),
					0.0001);
	}

	@Test
	void doesNotSplitDisabledConnection() {
		final var disabledConnection = Connection.of(0, 3, 0.5f, false, 0);
		final var chromosome = new NeatChromosome(3, 1, -1, 1, List.of(disabledConnection));
		final var handler = new NeatChromosomeAddNodeMutationHandler(RandomGenerator.getDefault(),
				new InnovationManager(1));

		final var mutatedConnections = handler.mutateConnection(AddNode.of(1.0), chromosome, disabledConnection, 0);

		assertEquals(List.of(disabledConnection), mutatedConnections);
	}

	@Test
	void doesNotDuplicateConnectionsWhenAnAlreadySplitGeneWasReenabled() {
		final RandomGenerator randomGenerator = () -> 0;
		final var handler = new NeatChromosomeAddNodeMutationHandler(randomGenerator, new InnovationManager(1));
		final var ancestralConnection = Connection.of(0, 3, 0.5f, true, 0);
		final var original = new NeatChromosome(3, 1, -1, 1, List.of(ancestralConnection));
		final var firstSplit = handler.mutateConnection(AddNode.of(1.0), original, ancestralConnection, 0);
		final var reenabledConnection = Connection.builder().from(firstSplit.getFirst()).isEnabled(true).build();
		final var chromosome = new NeatChromosome(3,
				1,
				-1,
				1,
				List.of(reenabledConnection, firstSplit.get(1), firstSplit.get(2)));

		final var mutated = handler.mutate(AddNode.of(1.0), chromosome);

		assertEquals(3, mutated.getConnections().size());
		assertEquals(
				1,
					mutated.getConnections()
							.stream()
							.filter(
									connection -> connection.fromNodeIndex() == firstSplit.get(1).fromNodeIndex()
											&& connection.toNodeIndex() == firstSplit.get(1).toNodeIndex())
							.count());
		assertEquals(
				1,
					mutated.getConnections()
							.stream()
							.filter(
									connection -> connection.fromNodeIndex() == firstSplit.get(2).fromNodeIndex()
											&& connection.toNodeIndex() == firstSplit.get(2).toNodeIndex())
							.count());
	}

	@Test
	void restoresOnlyMissingConnectionWhenPartOfAnExistingSplitWasDeleted() {
		final var handler = new NeatChromosomeAddNodeMutationHandler(RandomGenerator.getDefault(),
				new InnovationManager(1));
		final var ancestralConnection = Connection.of(0, 3, 0.5f, true, 0);
		final var original = new NeatChromosome(3, 1, -1, 1, List.of(ancestralConnection));
		final var firstSplit = handler.mutateConnection(AddNode.of(1.0), original, ancestralConnection, 0);
		final var firstConnection = firstSplit.get(1);
		final var secondConnection = firstSplit.get(2);

		final var missingFirstConnection = new NeatChromosome(3,
				1,
				-1,
				1,
				List.of(ancestralConnection, secondConnection));
		final var restoredFirst = handler
				.mutateConnection(AddNode.of(1.0), missingFirstConnection, ancestralConnection, 0);
		assertEquals(List.of(firstConnection), restoredFirst.stream().filter(Connection::isEnabled).toList());

		final var missingSecondConnection = new NeatChromosome(3,
				1,
				-1,
				1,
				List.of(ancestralConnection, firstConnection));
		final var restoredSecond = handler
				.mutateConnection(AddNode.of(1.0), missingSecondConnection, ancestralConnection, 0);
		assertEquals(List.of(secondConnection), restoredSecond.stream().filter(Connection::isEnabled).toList());
	}
}
