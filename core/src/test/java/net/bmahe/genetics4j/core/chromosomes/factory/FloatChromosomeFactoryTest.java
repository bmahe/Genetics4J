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

import net.bmahe.genetics4j.core.chromosomes.FloatChromosome;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableBitChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableFloatChromosomeSpec;

class FloatChromosomeFactoryTest {

	private static final float EPSILON = 0.0001F;

	@Test
	void randomIsRequired() {
		assertThrows(NullPointerException.class, () -> new FloatChromosomeFactory(null));
	}

	@Test
	void canHandleMissingParameter() {
		final var floatChromosomeFactory = new FloatChromosomeFactory(new Random());
		assertThrows(NullPointerException.class, () -> floatChromosomeFactory.canHandle(null));
	}

	@Test
	void canHandleTest() {
		final Random random = new Random();

		final var floatChromosomeFactory = new FloatChromosomeFactory(random);

		assertTrue(floatChromosomeFactory.canHandle(ImmutableFloatChromosomeSpec.of(10, 0f, 5f)));
		assertTrue(floatChromosomeFactory.canHandle(ImmutableFloatChromosomeSpec.of(100, 0f, 5f)));
		assertFalse(floatChromosomeFactory.canHandle(ImmutableBitChromosomeSpec.of(10)));
	}

	@Test
	void generateTest() {
		final RandomGenerator random = mock(RandomGenerator.class);
		final float[] expectedValues = new float[] { 0.0f, 1.0f, 2.0f, 3.0f, 9.0f };
		when(random.nextFloat())
				.thenReturn(expectedValues[0], expectedValues[1], expectedValues[2], expectedValues[3], expectedValues[4]);

		final var floatChromosomeFactory = new FloatChromosomeFactory(random);

		final int floatChromosomeSize = 5;
		final float minValue = 2.5F;
		final float valueRange = 8.2F;
		final float maxValue = minValue + valueRange;
		final var floatChromosomeSpec = ImmutableFloatChromosomeSpec.of(floatChromosomeSize, minValue, maxValue);

		final FloatChromosome floatChromosome = floatChromosomeFactory.generate(floatChromosomeSpec);
		assertEquals(floatChromosomeSize, floatChromosome.getNumAlleles());

		for (int i = 0; i < expectedValues.length; i++) {
			assertEquals(minValue + expectedValues[i] * valueRange, floatChromosome.getValues()[i], EPSILON);
		}
	}
}