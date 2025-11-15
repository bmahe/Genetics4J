package net.bmahe.genetics4j.samples.neat;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.bmahe.genetics4j.core.EASystem;
import net.bmahe.genetics4j.core.EASystemFactory;
import net.bmahe.genetics4j.core.Fitness;
import net.bmahe.genetics4j.core.evolutionlisteners.EvolutionListeners;
import net.bmahe.genetics4j.core.spec.EAConfiguration;
import net.bmahe.genetics4j.core.spec.EAConfiguration.Builder;
import net.bmahe.genetics4j.core.spec.Optimization;
import net.bmahe.genetics4j.core.spec.mutation.CreepMutation;
import net.bmahe.genetics4j.core.spec.mutation.MultiMutations;
import net.bmahe.genetics4j.core.spec.mutation.MutationPolicy;
import net.bmahe.genetics4j.core.spec.mutation.RandomMutation;
import net.bmahe.genetics4j.core.spec.selection.SelectionPolicy;
import net.bmahe.genetics4j.core.spec.selection.Tournament;
import net.bmahe.genetics4j.core.spec.statistics.distributions.NormalDistribution;
import net.bmahe.genetics4j.core.termination.Terminations;
import net.bmahe.genetics4j.neat.Activations;
import net.bmahe.genetics4j.neat.Connection;
import net.bmahe.genetics4j.neat.NeatEAExecutionContexts;
import net.bmahe.genetics4j.neat.NeatUtils;
import net.bmahe.genetics4j.neat.RecurrentNetwork;
import net.bmahe.genetics4j.neat.chromosomes.NeatChromosome;
import net.bmahe.genetics4j.neat.spec.NeatChromosomeSpec;
import net.bmahe.genetics4j.neat.spec.combination.NeatCombination;
import net.bmahe.genetics4j.neat.spec.mutation.AddConnection;
import net.bmahe.genetics4j.neat.spec.mutation.AddNode;
import net.bmahe.genetics4j.neat.spec.mutation.DeleteConnection;
import net.bmahe.genetics4j.neat.spec.mutation.DeleteNode;
import net.bmahe.genetics4j.neat.spec.mutation.NeatConnectionWeight;
import net.bmahe.genetics4j.neat.spec.mutation.SwitchStateMutation;
import net.bmahe.genetics4j.neat.spec.selection.NeatSelection;

public final class RecurrentParityExample {

	private static final Logger logger = LogManager.getLogger(RecurrentParityExample.class);

	private RecurrentParityExample() {
	}

	// tag::parity_sequences[]
	private static final List<List<Integer>> TRAINING_SEQUENCES = List.of(
			List.of(0, 1, 0, 1, 1, 0),
			List.of(1, 0, 1, 0, 1, 0, 0),
			List.of(1, 1, 1, 0, 0),
			List.of(0, 0, 0, 1, 1, 1),
			List.of(0, 1, 1, 0, 0, 1, 0),
			List.of(1, 0, 0, 1, 0));
	// end::parity_sequences[]

	public static void main(final String[] args) {
		final EAConfiguration<Float> configuration = buildParityConfiguration();
		final var executionContext = NeatEAExecutionContexts.<Float>standard()
				.populationSize(150)
				.addEvolutionListeners(EvolutionListeners.ofLogTopN(logger, 2))
				.build();

		final EASystem<Float> eaSystem = EASystemFactory.from(configuration, executionContext);
		final var result = eaSystem.evolve();

		logger.info("Best fitness: {}", result.bestFitness());
		describeBestChromosome(result.bestIndividual()
				.genotype()
				.getChromosome(0, NeatChromosome.class));
	}

	// tag::parity_configuration[]
	private static EAConfiguration<Float> buildParityConfiguration() {
		final Builder<Float> builder = new EAConfiguration.Builder<>();
		builder.chromosomeSpecs(NeatChromosomeSpec.of(2, 1, -3, 3))
				.parentSelectionPolicy(buildSelectionPolicy())
				.combinationPolicy(NeatCombination.build())
				.mutationPolicies(buildMutations())
				.fitness(createParityFitness(false))
				.optimization(Optimization.MAXIMIZE)
				.termination(Terminations.<Float>or(
						Terminations.ofStableFitness(250),
						Terminations.ofMaxGeneration(2000)));
		return builder.build();
	}
	// end::parity_configuration[]

	private static SelectionPolicy buildSelectionPolicy() {
		return NeatSelection.builder()
				.minSpeciesSize(1)
				.perSpeciesKeepRatio(0.25f)
				.speciesSelection(Tournament.of(3))
				.speciesPredicate(
						(i1, i2) -> NeatUtils.compatibilityDistance(i1.genotype(), i2.genotype(), 0, 2, 2, 1f) < 4.0)
				.build();
	}

	private static List<MutationPolicy> buildMutations() {
		return List.of(
				MultiMutations.of(CreepMutation.of(0.75f, NormalDistribution.of(0.0, 0.333)),
						RandomMutation.of(0.65f),
						NeatConnectionWeight.builder()
								.populationMutationProbability(0.8f)
								.build()),
				MultiMutations.of(SwitchStateMutation.of(0.02f),
						AddNode.of(0.2f),
						DeleteNode.of(0.15f),
						AddConnection.of(0.6f),
						DeleteConnection.of(0.4f)));
	}

	// tag::parity_fitness[]
	private static Fitness<Float> createParityFitness(final boolean verbose) {
		return (genotype) -> {
			final NeatChromosome chromosome = genotype.getChromosome(0, NeatChromosome.class);
			final RecurrentNetwork network = buildNetwork(chromosome);

			if (chromosome.getConnections()
					.isEmpty()) {
				return 0f;
			}

			final Integer outputNodeIndex = chromosome.getOutputNodeIndices()
					.iterator()
					.next();

				float cumulativeError = 0f;
				for (final List<Integer> sequence : TRAINING_SEQUENCES) {
					final float expectedValue = expectedParity(sequence);
					network.resetState();

					Map<Integer, Float> outputs = Map.of();
					for (final int bit : sequence) {
						outputs = network.step(Map.of(0, encodeBit(bit), 1, 1.0f));
					}

					final float prediction = outputs.getOrDefault(outputNodeIndex, 0.0f);
					final float error = Math.abs(expectedValue - prediction) * 0.5f;
					cumulativeError += error;

					if (verbose) {
						logger.info("Sequence {} -> expected {}, predicted {}", sequence, expectedValue, prediction);
					}
				}

			return TRAINING_SEQUENCES.size() - cumulativeError;
		};
	}
	// end::parity_fitness[]

	private static RecurrentNetwork buildNetwork(final NeatChromosome chromosome) {
		final Set<Integer> inputIndices = chromosome.getInputNodeIndices();
		final Set<Integer> outputIndices = chromosome.getOutputNodeIndices();
		final List<Connection> connections = chromosome.getConnections();

		return new RecurrentNetwork(inputIndices,
				outputIndices,
				connections,
				Activations.tanhFloat,
				12,
				1e-4f,
				0.0f);
	}

	private static float encodeBit(final int bit) {
		return bit == 0 ? -1.0f : 1.0f;
	}

	private static float expectedParity(final List<Integer> bits) {
		final long ones = bits.stream()
				.filter(bit -> bit == 1)
				.count();
		return ones % 2 == 0 ? -1.0f : 1.0f;
	}

	private static void describeBestChromosome(final NeatChromosome chromosome) {
		final RecurrentNetwork network = buildNetwork(chromosome);
		final Integer outputNodeIndex = chromosome.getOutputNodeIndices()
				.iterator()
				.next();

		for (final List<Integer> sequence : TRAINING_SEQUENCES) {
			network.resetState();
			Map<Integer, Float> outputs = Map.of();
			for (final int bit : sequence) {
				outputs = network.step(Map.of(0, encodeBit(bit), 1, 1.0f));
			}

			final float prediction = outputs.getOrDefault(outputNodeIndex, 0.0f);
			logger.info("Sequence {} -> {}", sequence, prediction);
		}
	}
}
