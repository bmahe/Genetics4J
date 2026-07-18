package net.bmahe.genetics4j.core.chromosomes.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Random;
import java.util.random.RandomGenerator;


import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.chromosomes.DoubleChromosome;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableBitChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableDoubleChromosomeSpec;

class DoubleChromosomeFactoryTest {

	private static final double EPSILON = 0.0001D;

	@Test
	void randomIsRequired() {
		assertThrows(NullPointerException.class, () -> new DoubleChromosomeFactory(null));
	}

	@Test
	void canHandleMissingParameter() {
		final var doubleChromosomeFactory = new DoubleChromosomeFactory(new Random());
		assertThrows(NullPointerException.class, () -> doubleChromosomeFactory.canHandle(null));
	}

	@Test
	void canHandleTest() {
		final Random random = new Random();

		final var doubleChromosomeFactory = new DoubleChromosomeFactory(random);

		assertTrue(doubleChromosomeFactory.canHandle(ImmutableDoubleChromosomeSpec.of(10, 0, 5)));
		assertTrue(doubleChromosomeFactory.canHandle(ImmutableDoubleChromosomeSpec.of(100, 0, 5)));
		assertFalse(doubleChromosomeFactory.canHandle(ImmutableBitChromosomeSpec.of(10)));
	}

	@Test
	void generateTest() {
		final RandomGenerator random = mock(RandomGenerator.class);
		final double[] expectedValues = new double[] { 0.0d, 1.0d, 2.0d, 3.0d, 9.0d };
		when(random.nextDouble())
				.thenReturn(expectedValues[0], expectedValues[1], expectedValues[2], expectedValues[3], expectedValues[4]);

		final var doubleChromosomeFactory = new DoubleChromosomeFactory(random);

		final int doubleChromosomeSize = 5;
		final double minValue = 2.5;
		final double valueRange = 8.2;
		final double maxValue = minValue + valueRange;
		final var doubleChromosomeSpec = ImmutableDoubleChromosomeSpec.of(doubleChromosomeSize, minValue, maxValue);

		final DoubleChromosome doubleChromosome = doubleChromosomeFactory.generate(doubleChromosomeSpec);
		assertEquals(doubleChromosomeSize, doubleChromosome.getNumAlleles());

		for (int i = 0; i < expectedValues.length; i++) {
			assertEquals(minValue + expectedValues[i] * valueRange, doubleChromosome.getValues()[i], EPSILON);
		}
	}
}