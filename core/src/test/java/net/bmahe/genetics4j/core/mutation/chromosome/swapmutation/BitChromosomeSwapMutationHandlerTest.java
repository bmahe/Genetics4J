package net.bmahe.genetics4j.core.mutation.chromosome.swapmutation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.BitSet;
import java.util.Random;
import java.util.random.RandomGenerator;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.chromosomes.BitChromosome;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableBitChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableIntChromosomeSpec;
import net.bmahe.genetics4j.core.spec.mutation.SwapMutation;

class BitChromosomeSwapMutationHandlerTest {

	@Test
	void randomIsRequired() {
		assertThrows(NullPointerException.class, () -> new BitChromosomeSwapMutationHandler(null));
	}

	@Test
	void canHandleNullMutationPolicy() {
		final BitChromosomeSwapMutationHandler handler = new BitChromosomeSwapMutationHandler(new Random());

		assertThrows(NullPointerException.class, () -> handler.canHandle(null, ImmutableBitChromosomeSpec.of(10)));
	}

	@Test
	void canHandleNullChromosomeSpec() {
		final BitChromosomeSwapMutationHandler handler = new BitChromosomeSwapMutationHandler(new Random());

		assertThrows(NullPointerException.class, () -> handler.canHandle(SwapMutation.ofFixedNumSwap(0.1, 2), null));
	}

	@Test
	void canHandle() {
		final BitChromosomeSwapMutationHandler handler = new BitChromosomeSwapMutationHandler(new Random());

		assertTrue(handler.canHandle(SwapMutation.ofFixedNumSwap(0.1, 2), ImmutableBitChromosomeSpec.of(10)));
		assertFalse(handler.canHandle(SwapMutation.ofFixedNumSwap(0.1, 2), ImmutableIntChromosomeSpec.of(10, 0, 100)));
	}

	@Test
	void mutateSwapsTwoAlleles() {
		final int index1 = 0;
		final int index2 = 2;

		final RandomGenerator random = mock(RandomGenerator.class);
		when(random.nextInt(anyInt())).thenReturn(index1, index2);

		final BitChromosomeSwapMutationHandler handler = new BitChromosomeSwapMutationHandler(random);

		final BitSet bitSet = new BitSet(4);
		bitSet.set(0, true);
		bitSet.set(1, false);
		bitSet.set(2, false);
		bitSet.set(3, true);

		final BitChromosome chromosome = new BitChromosome(4, bitSet);
		final BitChromosome mutated = handler.mutate(SwapMutation.ofFixedNumSwap(1.0, 1), chromosome);

		assertEquals(4, mutated.getNumAlleles());
		assertFalse(mutated.getBitSet().get(index1));
		assertTrue(mutated.getBitSet().get(index2));
		assertEquals(false, mutated.getBitSet().get(1));
		assertEquals(true, mutated.getBitSet().get(3));
	}
}
