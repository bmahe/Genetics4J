package net.bmahe.genetics4j.core.mutation.chromosome.creepmutation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Random;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;


import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.chromosomes.DoubleChromosome;
import net.bmahe.genetics4j.core.spec.chromosome.BitChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.DoubleChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableDoubleChromosomeSpec;
import net.bmahe.genetics4j.core.spec.mutation.CreepMutation;
import net.bmahe.genetics4j.core.spec.mutation.RandomMutation;
import net.bmahe.genetics4j.core.spec.statistics.distributions.UniformDistribution;

public class DoubleChromosomeCreepMutationHandlerTest {

	private static final double EPSILON = 0.0001D;

	@Test
	void randomIsRequired() {
		assertThrows(NullPointerException.class, () -> new DoubleChromosomeCreepMutationHandler(null));
	}

	@Test
	void canHandleNullMutationSpec() {
		final var doubleChromosomeCreepMutationHandler = new DoubleChromosomeCreepMutationHandler(new Random());

		assertThrows(
				NullPointerException.class,
					() -> doubleChromosomeCreepMutationHandler.canHandle(null, ImmutableDoubleChromosomeSpec.of(10, 0, 5)));
	}

	@Test
	void canHandleNullChromosomeSpec() {
		final var doubleChromosomeCreepMutationHandler = new DoubleChromosomeCreepMutationHandler(new Random());

		assertThrows(
				NullPointerException.class,
					() -> doubleChromosomeCreepMutationHandler.canHandle(CreepMutation.ofNormal(0.1, 0.0d, 1.0d), null));
	}

	@Test
	void canHandle() {
		final var doubleChromosomeCreepMutationHandler = new DoubleChromosomeCreepMutationHandler(new Random());

		assertTrue(
				doubleChromosomeCreepMutationHandler
						.canHandle(CreepMutation.ofNormal(0.1, 0.0d, 1.0d), DoubleChromosomeSpec.of(10, 0, 100)));
		assertFalse(
				doubleChromosomeCreepMutationHandler
						.canHandle(CreepMutation.ofNormal(0.1, 0.0d, 1.0d), BitChromosomeSpec.of(54)));
		assertFalse(doubleChromosomeCreepMutationHandler.canHandle(RandomMutation.of(0.1), BitChromosomeSpec.of(54)));
	}

	public void mutateValidate(final int flippedIndex, final double flippedValue, final double expectedFlippedValue,
			final double minValue, final double maxValue) {

		final RandomGenerator random = mock(RandomGenerator.class);
		when(random.nextInt(anyInt())).thenReturn(flippedIndex);
		when(random.nextDouble()).thenReturn(flippedValue);

		final var creepMutationHandler = new DoubleChromosomeCreepMutationHandler(random);

		final int numInts = 5;
		final double offset = -2.5;
		final double[] values = IntStream.range(0, numInts).asDoubleStream().map(d -> d + offset).toArray();
		final var chromosome = new DoubleChromosome(numInts, minValue, maxValue, values);
		final var mutatedChromosome = creepMutationHandler
				.mutate(CreepMutation.of(0.1, UniformDistribution.build()), chromosome);

		assertEquals(chromosome.getNumAlleles(), mutatedChromosome.getNumAlleles());
		for (int i = 0; i < numInts; i++) {
			final double expectedValue = i == flippedIndex ? expectedFlippedValue : i + offset;
			assertEquals(expectedValue, mutatedChromosome.getValues()[i], EPSILON, String.format("at index %d", i));
		}
	}

	@Test
	void mutateValidate() {

		final int flippedIndex = 2;
		final double minValue = -10.0d;
		final double maxValue = 10.0D;
		final double flippedValue = 0.05D;

		final double expectedFlippedValue = minValue + flippedValue * (maxValue - minValue) + flippedIndex - 2.5;
		mutateValidate(flippedIndex, flippedValue, expectedFlippedValue, minValue, maxValue);
	}

	@Test
	void mutateValidateBelowMin() {

		final int flippedIndex = 0;
		final double minValue = -10.0d;
		final double maxValue = 10.0D;
		final double flippedValue = 0.0D;

		/**
		 * Will end up -12.5 which is less than the minValue
		 */
		final double expectedFlippedValue = minValue + flippedValue * (maxValue - minValue) + flippedIndex - 2.5;
		mutateValidate(flippedIndex, flippedValue, minValue, minValue, maxValue);
	}

	@Test
	void mutateValidateAboveMax() {

		final int flippedIndex = 4;
		final double minValue = -10.0d;
		final double maxValue = 10.0D;
		final double flippedValue = 1.0D;

		/**
		 * Will end up 11 which is more than the maxValue
		 */
		final double expectedFlippedValue = minValue + flippedValue * (maxValue - minValue) + flippedIndex - 2.5;
		mutateValidate(flippedIndex, flippedValue, maxValue, minValue, maxValue);
	}
}