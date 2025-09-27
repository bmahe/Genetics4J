package net.bmahe.genetics4j.core.evaluation;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.EASystemFactory;
import net.bmahe.genetics4j.core.spec.EAConfiguration;
import net.bmahe.genetics4j.core.spec.EAExecutionContext;
import net.bmahe.genetics4j.core.spec.EAExecutionContexts;
import net.bmahe.genetics4j.core.spec.chromosome.BitChromosomeSpec;
import net.bmahe.genetics4j.core.spec.combination.SinglePointCrossover;
import net.bmahe.genetics4j.core.spec.mutation.RandomMutation;
import net.bmahe.genetics4j.core.spec.replacement.Elitism;
import net.bmahe.genetics4j.core.chromosomes.BitChromosome;
import net.bmahe.genetics4j.core.spec.selection.Tournament;
import net.bmahe.genetics4j.core.termination.Terminations;

class FitnessEvaluatorVirtualThreadTest {

	@Test
	void testVirtualThreadFactory() {
		// Test the factory method using the same pattern as EASystemTest

		final EAConfiguration<Integer> config = new EAConfiguration.Builder<Integer>()
				.chromosomeSpecs(BitChromosomeSpec.of(8))
				.parentSelectionPolicy(Tournament.of(2))
				.combinationPolicy(SinglePointCrossover.build())
				.mutationPolicies(RandomMutation.of(0.1))
				.fitness(genotype -> {
					final BitChromosome chromosome = genotype.getChromosome(0, BitChromosome.class);
					return chromosome.getBitSet()
							.cardinality(); // Count of 1s
				})
				.termination(Terminations.ofMaxGeneration(1))
				.build();

		final EAExecutionContext<Integer> context = EAExecutionContexts.<Integer>forScalarFitness()
				.populationSize(10)
				.build();

		// Test that the factory method works and creates a valid EASystem
		assertNotNull(EASystemFactory.fromWithVirtualThreads(config, context));
	}
}