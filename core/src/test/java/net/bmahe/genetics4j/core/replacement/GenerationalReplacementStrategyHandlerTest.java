package net.bmahe.genetics4j.core.replacement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.Population;
import net.bmahe.genetics4j.core.chromosomes.Chromosome;
import net.bmahe.genetics4j.core.chromosomes.IntChromosome;
import net.bmahe.genetics4j.core.selection.Selector;
import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;
import net.bmahe.genetics4j.core.spec.EAExecutionContext;
import net.bmahe.genetics4j.core.spec.EAExecutionContexts;
import net.bmahe.genetics4j.core.spec.replacement.DeleteNLast;
import net.bmahe.genetics4j.core.spec.replacement.GenerationalReplacement;
import net.bmahe.genetics4j.core.spec.selection.RandomSelection;

class GenerationalReplacementStrategyHandlerTest {

	@Test
	void canHandleRequiresReplacementStrategy() {
		final GenerationalReplacementStrategyHandler<Double> handler = new GenerationalReplacementStrategyHandler<>();

		assertThrows(NullPointerException.class, () -> handler.canHandle(null));
	}

	@Test
	void canHandle() {
		final GenerationalReplacementStrategyHandler<Double> handler = new GenerationalReplacementStrategyHandler<>();

		assertTrue(
				handler.canHandle(
						GenerationalReplacement.builder().offspringSelectionPolicy(RandomSelection.build()).build()));
		assertFalse(handler.canHandle(DeleteNLast.of(0.2, RandomSelection.build())));
	}

	@Test
	void resolveRequiresNonNullArgs() {
		final GenerationalReplacementStrategyHandler<Double> handler = new GenerationalReplacementStrategyHandler<>();

		final GenerationalReplacement spec = GenerationalReplacement.builder()
				.offspringSelectionPolicy(RandomSelection.build())
				.build();

		assertThrows(NullPointerException.class, () -> handler.resolve(null, null, null, spec));
	}

	@Test
	void resolveRequiresGenerationalReplacement() {
		final EAExecutionContext<Double> eaExecutionContext = EAExecutionContexts.<Double>forScalarFitness()
				.populationSize(100)
				.build();
		final GenerationalReplacementStrategyHandler<Double> handler = new GenerationalReplacementStrategyHandler<>();

		assertThrows(NullPointerException.class, () -> handler.resolve(eaExecutionContext, null, null, null));
	}

	@Test
	void selectReturnsOffspringOnly() {
		final int populationSize = 10;
		final List<Genotype> population = new ArrayList<>(populationSize);
		final List<Double> populationScores = new ArrayList<>(populationSize);
		for (int i = 0; i < populationSize; i++) {
			final IntChromosome intChromosome = new IntChromosome(4, 0, 10, new int[] { i, i + 1, i + 2, i + 3 });
			population.add(new Genotype(new Chromosome[] { intChromosome }));
			populationScores.add((double) i);
		}

		final List<Genotype> offsprings = new ArrayList<>(populationSize);
		final List<Double> offspringScores = new ArrayList<>(populationSize);
		for (int i = 0; i < populationSize; i++) {
			final IntChromosome intChromosome = new IntChromosome(4,
					0,
					10,
					new int[] { 100 + i, 101 + i, 102 + i, 103 + i });
			offsprings.add(new Genotype(new Chromosome[] { intChromosome }));
			offspringScores.add((double) (i * 100));
		}

		final GenerationalReplacement spec = GenerationalReplacement.builder()
				.offspringSelectionPolicy(RandomSelection.build())
				.build();

		final Selector<Double> mockSelector = mock(Selector.class);
		when(mockSelector.select(any(), anyLong(), anyInt(), any(), any()))
				.thenReturn(new Population<>(offsprings, offspringScores));

		final GenerationalReplacementImpl<Double> impl = new GenerationalReplacementImpl<>(spec, mockSelector);

		final AbstractEAConfiguration<Double> mockEAConfig = mock(AbstractEAConfiguration.class);
		when(mockEAConfig.fitnessComparator()).thenReturn(Comparator.naturalOrder());

		final Population<Double> nextGen = impl
				.select(mockEAConfig, 0L, populationSize, population, populationScores, offsprings, offspringScores);

		assertNotNull(nextGen);
		assertEquals(populationSize, nextGen.size());
		assertTrue(nextGen.getAllGenotypes().containsAll(offsprings));
		for (int i = 0; i < populationSize; i++) {
			assertFalse(nextGen.getAllGenotypes().contains(population.get(i)));
		}
	}
}
