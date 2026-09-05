package net.bmahe.genetics4j.core.combination.multicombinations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Random;
import java.util.random.RandomGenerator;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.chromosomes.Chromosome;
import net.bmahe.genetics4j.core.chromosomes.IntChromosome;
import net.bmahe.genetics4j.core.combination.ChromosomeCombinator;
import net.bmahe.genetics4j.core.combination.ChromosomeCombinatorResolver;
import net.bmahe.genetics4j.core.spec.EAExecutionContext;
import net.bmahe.genetics4j.core.spec.EAExecutionContexts;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableIntChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.IntChromosomeSpec;
import net.bmahe.genetics4j.core.spec.combination.MultiCombinations;
import net.bmahe.genetics4j.core.spec.combination.PickFirstParent;
import net.bmahe.genetics4j.core.spec.combination.SinglePointCrossover;

class MultiCombinationsHandlerTest {

	@Test
	void randomIsRequired() {
		assertThrows(NullPointerException.class, () -> new MultiCombinationsHandler<Double>(null));
	}

	@Test
	void canHandleRequiresCombinationPolicy() {
		final MultiCombinationsHandler<Double> handler = new MultiCombinationsHandler<>(new Random());

		assertThrows(
				NullPointerException.class,
				() -> handler.canHandle(null, null, ImmutableIntChromosomeSpec.of(10, 0, 100)));
	}

	@Test
	void canHandleRequiresChromosomeSpec() {
		final MultiCombinationsHandler<Double> handler = new MultiCombinationsHandler<>(new Random());

		assertThrows(
				NullPointerException.class,
				() -> handler.canHandle(null, MultiCombinations.of(PickFirstParent.build()), null));
	}

	@Test
	void canHandle() {
		final EAExecutionContext<Double> eaExecutionContext = EAExecutionContexts.<Double>forScalarFitness()
				.populationSize(100)
				.build();
		final ChromosomeCombinatorResolver<Double> resolver = new ChromosomeCombinatorResolver<>(eaExecutionContext);
		final MultiCombinationsHandler<Double> handler = new MultiCombinationsHandler<>(new Random());
		final IntChromosomeSpec chromosomeSpec = ImmutableIntChromosomeSpec.of(10, 0, 100);

		assertTrue(
				handler.canHandle(
						resolver,
						MultiCombinations.of(PickFirstParent.build(), SinglePointCrossover.build()),
						chromosomeSpec));
		assertFalse(handler.canHandle(resolver, PickFirstParent.build(), chromosomeSpec));
		assertFalse(handler.canHandle(resolver, SinglePointCrossover.build(), chromosomeSpec));
	}

	@Test
	void resolvePicksRandomCombinator() {
		final RandomGenerator random = mock(RandomGenerator.class);
		when(random.nextInt(anyInt())).thenReturn(0);

		final EAExecutionContext<Double> eaExecutionContext = EAExecutionContexts.<Double>forScalarFitness()
				.populationSize(100)
				.build();
		final ChromosomeCombinatorResolver<Double> resolver = new ChromosomeCombinatorResolver<>(eaExecutionContext);
		final MultiCombinationsHandler<Double> handler = new MultiCombinationsHandler<>(random);
		final IntChromosomeSpec chromosomeSpec = ImmutableIntChromosomeSpec.of(10, 0, 100);

		final ChromosomeCombinator<Double> combinator = handler
				.resolve(resolver, MultiCombinations.of(PickFirstParent.build()), chromosomeSpec);

		assertNotNull(combinator);

		final IntChromosome chromosome1 = new IntChromosome(4, 0, 10, new int[] { 0, 1, 2, 3 });
		final IntChromosome chromosome2 = new IntChromosome(4, 0, 10, new int[] { 3, 2, 1, 0 });
		final List<Chromosome> result = combinator.combine(null, chromosome1, 1.0, chromosome2, 2.0);

		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals(chromosome1, result.getFirst());
	}
}
