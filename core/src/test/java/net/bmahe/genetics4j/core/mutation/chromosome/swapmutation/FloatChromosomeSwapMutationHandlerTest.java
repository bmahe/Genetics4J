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

import net.bmahe.genetics4j.core.chromosomes.FloatChromosome;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableBitChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableFloatChromosomeSpec;
import net.bmahe.genetics4j.core.spec.mutation.SwapMutation;

class FloatChromosomeSwapMutationHandlerTest {

	@Test
	void randomIsRequired() {
		assertThrows(NullPointerException.class, () -> new FloatChromosomeSwapMutationHandler(null));
	}

	@Test
	void canHandleNullMutationPolicy() {
		final FloatChromosomeSwapMutationHandler handler = new FloatChromosomeSwapMutationHandler(new Random());

		assertThrows(
				NullPointerException.class,
				() -> handler.canHandle(null, ImmutableFloatChromosomeSpec.of(10, 0.0f, 5.0f)));
	}

	@Test
	void canHandleNullChromosomeSpec() {
		final FloatChromosomeSwapMutationHandler handler = new FloatChromosomeSwapMutationHandler(new Random());

		assertThrows(NullPointerException.class, () -> handler.canHandle(SwapMutation.ofFixedNumSwap(0.1, 2), null));
	}

	@Test
	void canHandle() {
		final FloatChromosomeSwapMutationHandler handler = new FloatChromosomeSwapMutationHandler(new Random());

		assertTrue(
				handler.canHandle(SwapMutation.ofFixedNumSwap(0.1, 2), ImmutableFloatChromosomeSpec.of(10, 0.0f, 100.0f)));
		assertFalse(handler.canHandle(SwapMutation.ofFixedNumSwap(0.1, 2), ImmutableBitChromosomeSpec.of(54)));
	}

	@Test
	void mutateSwapsTwoAlleles() {
		final int index1 = 0;
		final int index2 = 2;

		final RandomGenerator random = mock(RandomGenerator.class);
		when(random.nextInt(anyInt())).thenReturn(index1, index2);

		final FloatChromosomeSwapMutationHandler handler = new FloatChromosomeSwapMutationHandler(random);

		final float[] values = { 1.0f, 2.0f, 3.0f, 4.0f };
		final FloatChromosome chromosome = new FloatChromosome(4, 0.0f, 100.0f, values);
		final FloatChromosome mutated = handler.mutate(SwapMutation.ofFixedNumSwap(1.0, 1), chromosome);

		assertEquals(4, mutated.getNumAlleles());
		assertEquals(3.0f, mutated.getValues()[index1]);
		assertEquals(1.0f, mutated.getValues()[index2]);
		assertEquals(2.0f, mutated.getValues()[1]);
		assertEquals(4.0f, mutated.getValues()[3]);
	}
}
