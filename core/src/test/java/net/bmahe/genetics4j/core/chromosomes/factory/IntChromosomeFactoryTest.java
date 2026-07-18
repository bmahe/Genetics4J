package net.bmahe.genetics4j.core.chromosomes.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Random;
import java.util.random.RandomGenerator;


import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.chromosomes.IntChromosome;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableBitChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableIntChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.IntChromosomeSpec;

class IntChromosomeFactoryTest {

	@Test
	void randomIsRequired() {
		assertThrows(NullPointerException.class, () -> new IntChromosomeFactory(null));
	}

	@Test
	void canHandleMissingParameter() {
		final IntChromosomeFactory intChromosomeFactory = new IntChromosomeFactory(new Random());
		assertThrows(NullPointerException.class, () -> intChromosomeFactory.canHandle(null));
	}

	@Test
	void canHandleTest() {
		final Random random = new Random();

		final IntChromosomeFactory intChromosomeFactory = new IntChromosomeFactory(random);

		assertTrue(intChromosomeFactory.canHandle(ImmutableIntChromosomeSpec.of(10, 0, 5)));
		assertTrue(intChromosomeFactory.canHandle(ImmutableIntChromosomeSpec.of(100, 0, 5)));
		assertFalse(intChromosomeFactory.canHandle(ImmutableBitChromosomeSpec.of(10)));
	}

	@Test
	void generateTest() {
		final RandomGenerator random = mock(RandomGenerator.class);
		when(random.nextInt(anyInt())).thenReturn(0, 1, 2, 3, 9);

		final IntChromosomeFactory intChromosomeFactory = new IntChromosomeFactory(random);

		final int intChromosomeSize = 5;
		final IntChromosomeSpec intChromosomeSpec = IntChromosomeSpec.of(intChromosomeSize, 0, 10);

		final IntChromosome intChromosome = intChromosomeFactory.generate(intChromosomeSpec);
		assertEquals(intChromosomeSize, intChromosome.getNumAlleles());
		assertEquals(0, intChromosome.getValues()[0]);
		assertEquals(1, intChromosome.getValues()[1]);
		assertEquals(2, intChromosome.getValues()[2]);
		assertEquals(3, intChromosome.getValues()[3]);
		assertEquals(9, intChromosome.getValues()[4]);
	}
}