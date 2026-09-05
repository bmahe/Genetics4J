package net.bmahe.genetics4j.core.selection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.Population;
import net.bmahe.genetics4j.core.chromosomes.Chromosome;
import net.bmahe.genetics4j.core.chromosomes.IntChromosome;
import net.bmahe.genetics4j.core.spec.EAConfiguration;
import net.bmahe.genetics4j.core.spec.EAExecutionContext;
import net.bmahe.genetics4j.core.spec.EAExecutionContexts;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableBitChromosomeSpec;
import net.bmahe.genetics4j.core.spec.combination.SinglePointCrossover;
import net.bmahe.genetics4j.core.spec.selection.RandomSelection;
import net.bmahe.genetics4j.core.spec.selection.SelectAll;
import net.bmahe.genetics4j.core.spec.selection.Tournament;
import net.bmahe.genetics4j.core.termination.Terminations;

class SelectAllPolicyHandlerTest {

	private final EAConfiguration<Double> SIMPLE_EA_CONFIGURATION = new EAConfiguration.Builder<Double>()
			.addChromosomeSpecs(ImmutableBitChromosomeSpec.of(3))
			.parentSelectionPolicy(RandomSelection.build())
			.combinationPolicy(SinglePointCrossover.build())
			.fitness(genoType -> genoType.hashCode() / Double.MAX_VALUE * 10.0)
			.termination(Terminations.ofMaxGeneration(100))
			.build();

	@Test
	void canHandleRequiresSelectionPolicy() {
		final SelectAllPolicyHandler<Double> handler = new SelectAllPolicyHandler<>();

		assertThrows(NullPointerException.class, () -> handler.canHandle(null));
	}

	@Test
	void canHandle() {
		final SelectAllPolicyHandler<Double> handler = new SelectAllPolicyHandler<>();

		assertTrue(handler.canHandle(SelectAll.build()));
		assertFalse(handler.canHandle(Tournament.of(2)));
		assertFalse(handler.canHandle(RandomSelection.build()));
	}

	@Test
	void resolveRequiresSelectAll() {
		final EAExecutionContext<Double> eaExecutionContext = EAExecutionContexts.<Double>forScalarFitness()
				.populationSize(100)
				.build();
		final SelectAllPolicyHandler<Double> handler = new SelectAllPolicyHandler<>();

		assertThrows(
				NullPointerException.class,
				() -> handler.resolve(eaExecutionContext, SIMPLE_EA_CONFIGURATION, null, null));
	}

	@Test
	void selectCyclesThroughPopulation() {
		final int populationSize = 5;
		final List<Genotype> population = new ArrayList<>(populationSize);
		final List<Double> fitnessScore = new ArrayList<>(populationSize);

		for (int i = 0; i < populationSize; i++) {
			final IntChromosome intChromosome = new IntChromosome(4, 0, 10, new int[] { i, i + 1, i + 2, i + 3 });
			final Genotype genotype = new Genotype(new Chromosome[] { intChromosome });
			population.add(genotype);
			fitnessScore.add((double) i * 10);
		}

		final EAExecutionContext<Double> eaExecutionContext = EAExecutionContexts.<Double>forScalarFitness()
				.populationSize(100)
				.build();
		final SelectAllPolicyHandler<Double> handler = new SelectAllPolicyHandler<>();
		final Selector<Double> selector = handler
				.resolve(eaExecutionContext, SIMPLE_EA_CONFIGURATION, null, SelectAll.build());

		final int numIndividuals = 7;
		final Population<Double> selected = selector
				.select(SIMPLE_EA_CONFIGURATION, 0L, numIndividuals, population, fitnessScore);

		assertNotNull(selected);
		assertEquals(numIndividuals, selected.size());

		for (int i = 0; i < numIndividuals; i++) {
			assertEquals(population.get(i % populationSize), selected.getGenotype(i));
		}
	}

	@Test
	void selectRequiresPositiveNumIndividuals() {
		final SelectAllPolicyHandler<Double> handler = new SelectAllPolicyHandler<>();
		final Selector<Double> selector = handler.resolve(null, SIMPLE_EA_CONFIGURATION, null, SelectAll.build());

		assertThrows(
				IllegalArgumentException.class,
				() -> selector
						.select(SIMPLE_EA_CONFIGURATION, 0L, 0, List.of(new Genotype(new Chromosome[] {})), List.of(1.0)));
	}

	@Test
	void selectRequiresNonEmptyPopulation() {
		final SelectAllPolicyHandler<Double> handler = new SelectAllPolicyHandler<>();
		final Selector<Double> selector = handler.resolve(null, SIMPLE_EA_CONFIGURATION, null, SelectAll.build());

		assertThrows(
				IllegalArgumentException.class,
				() -> selector.select(SIMPLE_EA_CONFIGURATION, 0L, 1, Collections.emptyList(), Collections.emptyList()));
	}
}
