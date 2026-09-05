package net.bmahe.genetics4j.core.mutation.chromosome.swapmutation;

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
import net.bmahe.genetics4j.core.spec.mutation.SwapMutation;

class IntChromosomeSwapMutationHandlerTest {

	@Test
	void randomIsRequired() {
		assertThrows(NullPointerException.class, () -> new IntChromosomeSwapMutationHandler(null));
	}

	@Test
	void canHandleNullMutationPolicy() {
		final IntChromosomeSwapMutationHandler handler = new IntChromosomeSwapMutationHandler(new Random());

		assertThrows(NullPointerException.class, () -> handler.canHandle(null, ImmutableIntChromosomeSpec.of(10, 0, 5)));
	}

	@Test
	void canHandleNullChromosomeSpec() {
		final IntChromosomeSwapMutationHandler handler = new IntChromosomeSwapMutationHandler(new Random());

		assertThrows(NullPointerException.class, () -> handler.canHandle(SwapMutation.ofFixedNumSwap(0.1, 2), null));
	}

	@Test
	void canHandle() {
		final IntChromosomeSwapMutationHandler handler = new IntChromosomeSwapMutationHandler(new Random());

		assertTrue(handler.canHandle(SwapMutation.ofFixedNumSwap(0.1, 2), ImmutableIntChromosomeSpec.of(10, 0, 100)));
		assertFalse(handler.canHandle(SwapMutation.ofFixedNumSwap(0.1, 2), ImmutableBitChromosomeSpec.of(54)));
	}

	@Test
	void mutateSwapsTwoAlleles() {
		final int index1 = 1;
		final int index2 = 3;

		final RandomGenerator random = mock(RandomGenerator.class);
		when(random.nextInt(anyInt())).thenReturn(index1, index2);

		final IntChromosomeSwapMutationHandler handler = new IntChromosomeSwapMutationHandler(random);

		final int[] values = { 10, 20, 30, 40, 50 };
		final IntChromosome chromosome = new IntChromosome(5, 0, 100, values);
		final IntChromosome mutated = handler.mutate(SwapMutation.ofFixedNumSwap(1.0, 1), chromosome);

		assertEquals(5, mutated.getNumAlleles());
		assertEquals(40, mutated.getValues()[index1]);
		assertEquals(20, mutated.getValues()[index2]);
		assertEquals(10, mutated.getValues()[0]);
		assertEquals(30, mutated.getValues()[2]);
		assertEquals(50, mutated.getValues()[4]);
	}

	@Test
	void mutatePreservesSizeAndBounds() {
		final RandomGenerator random = mock(RandomGenerator.class);
		when(random.nextInt(anyInt())).thenReturn(0, 1);

		final IntChromosomeSwapMutationHandler handler = new IntChromosomeSwapMutationHandler(random);

		final int[] values = { 5, 10, 15 };
		final IntChromosome chromosome = new IntChromosome(3, 0, 100, values);
		final IntChromosome mutated = handler.mutate(SwapMutation.ofFixedNumSwap(1.0, 1), chromosome);

		assertEquals(chromosome.getSize(), mutated.getSize());
		assertEquals(chromosome.getMinValue(), mutated.getMinValue());
		assertEquals(chromosome.getMaxValue(), mutated.getMaxValue());
	}
}
