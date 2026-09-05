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

import net.bmahe.genetics4j.core.chromosomes.DoubleChromosome;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableBitChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableDoubleChromosomeSpec;
import net.bmahe.genetics4j.core.spec.mutation.SwapMutation;

class DoubleChromosomeSwapMutationHandlerTest {

	@Test
	void randomIsRequired() {
		assertThrows(NullPointerException.class, () -> new DoubleChromosomeSwapMutationHandler(null));
	}

	@Test
	void canHandleNullMutationPolicy() {
		final DoubleChromosomeSwapMutationHandler handler = new DoubleChromosomeSwapMutationHandler(new Random());

		assertThrows(
				NullPointerException.class,
				() -> handler.canHandle(null, ImmutableDoubleChromosomeSpec.of(10, 0.0, 5.0)));
	}

	@Test
	void canHandleNullChromosomeSpec() {
		final DoubleChromosomeSwapMutationHandler handler = new DoubleChromosomeSwapMutationHandler(new Random());

		assertThrows(NullPointerException.class, () -> handler.canHandle(SwapMutation.ofFixedNumSwap(0.1, 2), null));
	}

	@Test
	void canHandle() {
		final DoubleChromosomeSwapMutationHandler handler = new DoubleChromosomeSwapMutationHandler(new Random());

		assertTrue(
				handler.canHandle(SwapMutation.ofFixedNumSwap(0.1, 2), ImmutableDoubleChromosomeSpec.of(10, 0.0, 100.0)));
		assertFalse(handler.canHandle(SwapMutation.ofFixedNumSwap(0.1, 2), ImmutableBitChromosomeSpec.of(54)));
	}

	@Test
	void mutateSwapsTwoAlleles() {
		final int index1 = 0;
		final int index2 = 2;

		final RandomGenerator random = mock(RandomGenerator.class);
		when(random.nextInt(anyInt())).thenReturn(index1, index2);

		final DoubleChromosomeSwapMutationHandler handler = new DoubleChromosomeSwapMutationHandler(random);

		final double[] values = { 1.0, 2.0, 3.0, 4.0 };
		final DoubleChromosome chromosome = new DoubleChromosome(4, 0.0, 100.0, values);
		final DoubleChromosome mutated = handler.mutate(SwapMutation.ofFixedNumSwap(1.0, 1), chromosome);

		assertEquals(4, mutated.getNumAlleles());
		assertEquals(3.0, mutated.getValues()[index1]);
		assertEquals(1.0, mutated.getValues()[index2]);
		assertEquals(2.0, mutated.getValues()[1]);
		assertEquals(4.0, mutated.getValues()[3]);
	}
}
