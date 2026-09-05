package net.bmahe.genetics4j.core.selection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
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
import net.bmahe.genetics4j.core.spec.selection.MultiSelections;
import net.bmahe.genetics4j.core.spec.selection.RandomSelection;
import net.bmahe.genetics4j.core.spec.selection.SelectAll;
import net.bmahe.genetics4j.core.spec.selection.Tournament;
import net.bmahe.genetics4j.core.termination.Terminations;

class MultiSelectionsPolicyHandlerTest {

	private final EAConfiguration<Double> SIMPLE_EA_CONFIGURATION = new EAConfiguration.Builder<Double>()
			.addChromosomeSpecs(ImmutableBitChromosomeSpec.of(3))
			.parentSelectionPolicy(RandomSelection.build())
			.combinationPolicy(SinglePointCrossover.build())
			.fitness(genoType -> genoType.hashCode() / Double.MAX_VALUE * 10.0)
			.termination(Terminations.ofMaxGeneration(100))
			.build();

	@Test
	void canHandleRequiresSelectionPolicy() {
		final MultiSelectionsPolicyHandler<Double> handler = new MultiSelectionsPolicyHandler<>();

		assertThrows(NullPointerException.class, () -> handler.canHandle(null));
	}

	@Test
	void canHandle() {
		final MultiSelectionsPolicyHandler<Double> handler = new MultiSelectionsPolicyHandler<>();

		assertTrue(handler.canHandle(MultiSelections.of(Tournament.of(2), RandomSelection.build())));
		assertFalse(handler.canHandle(Tournament.of(2)));
		assertFalse(handler.canHandle(RandomSelection.build()));
	}

	@Test
	void resolveRequiresMultiSelections() {
		final EAExecutionContext<Double> eaExecutionContext = EAExecutionContexts.<Double>forScalarFitness()
				.populationSize(100)
				.build();
		final SelectionPolicyHandlerResolver<Double> resolver = new SelectionPolicyHandlerResolver<>(eaExecutionContext);
		final MultiSelectionsPolicyHandler<Double> handler = new MultiSelectionsPolicyHandler<>();

		assertThrows(
				NullPointerException.class,
				() -> handler.resolve(eaExecutionContext, SIMPLE_EA_CONFIGURATION, resolver, null));
	}

	@Test
	void selectSplitsAcrossSelectors() {
		final int populationSize = 10;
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
		final SelectionPolicyHandlerResolver<Double> resolver = new SelectionPolicyHandlerResolver<>(eaExecutionContext);

		final MultiSelectionsPolicyHandler<Double> handler = new MultiSelectionsPolicyHandler<>();
		final Selector<Double> selector = handler.resolve(
				eaExecutionContext,
				SIMPLE_EA_CONFIGURATION,
				resolver,
				MultiSelections.of(SelectAll.build(), SelectAll.build()));

		final int numIndividuals = 6;
		final Population<Double> selected = selector
				.select(SIMPLE_EA_CONFIGURATION, 0L, numIndividuals, population, fitnessScore);

		assertNotNull(selected);
		assertEquals(numIndividuals, selected.size());

		for (int i = 0; i < numIndividuals; i++) {
			assertEquals(population.get(i % (numIndividuals / 2)), selected.getGenotype(i));
		}
	}
}
