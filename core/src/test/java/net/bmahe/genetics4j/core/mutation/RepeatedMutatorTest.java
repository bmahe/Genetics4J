package net.bmahe.genetics4j.core.mutation;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.random.RandomGenerator;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.chromosomes.IntChromosome;
import net.bmahe.genetics4j.core.spec.mutation.RandomMutation;
import net.bmahe.genetics4j.core.spec.mutation.RepeatedMutation;

class RepeatedMutatorTest {

	@Test
	void constructorArgumentsAreRequired() {
		final RandomGenerator randomGenerator = mock(RandomGenerator.class);
		final RepeatedMutation repeatedMutation = RepeatedMutation.ofExactly(1, RandomMutation.of(0.1));
		final Mutator childMutator = mock(Mutator.class);

		assertThrows(NullPointerException.class, () -> new RepeatedMutator(null, repeatedMutation, childMutator));
		assertThrows(NullPointerException.class, () -> new RepeatedMutator(randomGenerator, null, childMutator));
		assertThrows(NullPointerException.class, () -> new RepeatedMutator(randomGenerator, repeatedMutation, null));
	}

	@Test
	void fixedRepetitionsAreChainedWithoutRandomSampling() {
		final RandomGenerator randomGenerator = mock(RandomGenerator.class);
		final Mutator childMutator = mock(Mutator.class);
		final RepeatedMutation repeatedMutation = RepeatedMutation.ofExactly(3, RandomMutation.of(0.1));
		final Mutator mutator = new RepeatedMutator(randomGenerator, repeatedMutation, childMutator);
		final Genotype original = genotype(0);
		final Genotype firstMutation = genotype(1);
		final Genotype secondMutation = genotype(2);
		final Genotype thirdMutation = genotype(3);

		when(childMutator.mutate(7, original)).thenReturn(firstMutation);
		when(childMutator.mutate(7, firstMutation)).thenReturn(secondMutation);
		when(childMutator.mutate(7, secondMutation)).thenReturn(thirdMutation);

		assertSame(thirdMutation, mutator.mutate(7, original));
		verifyNoInteractions(randomGenerator);
		verify(childMutator).mutate(7, original);
		verify(childMutator).mutate(7, firstMutation);
		verify(childMutator).mutate(7, secondMutation);
	}

	@Test
	void variableRepetitionsAreSampledForEveryGenotype() {
		final RandomGenerator randomGenerator = mock(RandomGenerator.class);
		final Mutator childMutator = mock(Mutator.class);
		final RepeatedMutation repeatedMutation = RepeatedMutation.of(2, 4, RandomMutation.of(0.1));
		final Mutator mutator = new RepeatedMutator(randomGenerator, repeatedMutation, childMutator);
		final Genotype genotype = genotype(0);

		when(randomGenerator.nextLong(2L, 5L)).thenReturn(2L, 4L);
		when(childMutator.mutate(9, genotype)).thenReturn(genotype);

		assertSame(genotype, mutator.mutate(9, genotype));
		assertSame(genotype, mutator.mutate(9, genotype));
		verify(randomGenerator, times(2)).nextLong(2L, 5L);
		verify(childMutator, times(6)).mutate(9, genotype);
	}

	@Test
	void mutateArgumentsAreValidated() {
		final RandomGenerator randomGenerator = mock(RandomGenerator.class);
		final Mutator childMutator = mock(Mutator.class);
		final RepeatedMutation repeatedMutation = RepeatedMutation.ofExactly(1, RandomMutation.of(0.1));
		final Mutator mutator = new RepeatedMutator(randomGenerator, repeatedMutation, childMutator);

		assertThrows(IllegalArgumentException.class, () -> mutator.mutate(-1, genotype(0)));
		assertThrows(NullPointerException.class, () -> mutator.mutate(0, null));
	}

	private Genotype genotype(final int value) {
		return new Genotype(new IntChromosome(1, 0, 10, new int[] { value }));
	}
}
