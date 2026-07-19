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

public final class RecurrentControlExample {

	private static final Logger logger = LogManager.getLogger(RecurrentControlExample.class);

	private RecurrentControlExample() {
	}

	// tag::control_scenarios[]
	private static final List<Float> START_POSITIONS = List.of(-4.0f, -2.5f, 2.5f, 4.0f);
	private static final float TARGET_POSITION = 0.0F;
	private static final float DT = 0.25F;
	private static final int HORIZON_STEPS = 28;
	private static final float MAX_THRUST = 1.0F;
	private static final float POSITION_NORMALIZER = 5.0F;
	// end::control_scenarios[]

	public static void main(final String[] args) {
		final EAConfiguration<Float> configuration = buildControlConfiguration();
		final var executionContext = NeatEAExecutionContexts.<Float>standard()
				.populationSize(200)
				.addEvolutionListeners(EvolutionListeners.ofLogTopN(logger, 2))
				.build();

		final EASystem<Float> eaSystem = EASystemFactory.from(configuration, executionContext);
		final var result = eaSystem.evolve();

		logger.info("Best controller fitness: {}", result.bestFitness());
		describeBestController(result.bestIndividual().genotype().getChromosome(0, NeatChromosome.class));
	}

	// tag::control_configuration[]
	private static EAConfiguration<Float> buildControlConfiguration() {
		final Builder<Float> builder = new EAConfiguration.Builder<>();
		builder.chromosomeSpecs(NeatChromosomeSpec.of(2, 1, -4, 4))
				.parentSelectionPolicy(buildSelectionPolicy())
				.combinationPolicy(NeatCombination.build())
				.mutationPolicies(buildMutations())
				.fitness(createControllerFitness(false))
				.optimization(Optimization.MAXIMIZE)
				.termination(Terminations.<Float>or(Terminations.ofStableFitness(400), Terminations.ofMaxGeneration(2500)));
		return builder.build();
	}
	// end::control_configuration[]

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
				MultiMutations.of(
						CreepMutation.of(0.75f, NormalDistribution.of(0.0, 0.333)),
							RandomMutation.of(0.65f),
							NeatConnectionWeight.builder().populationMutationProbability(0.8f).build()),
					MultiMutations.of(
							SwitchStateMutation.of(0.02f),
								AddNode.of(0.2f),
								DeleteNode.of(0.15f),
								AddConnection.builder()
										.populationMutationProbability(0.6f)
										.allowOutputNodeAsSource(true)
										.build(),
								DeleteConnection.of(0.4f)));
	}

	// tag::control_fitness[]
	private static Fitness<Float> createControllerFitness(final boolean verbose) {
		return genotype -> {
			final NeatChromosome chromosome = genotype.getChromosome(0, NeatChromosome.class);
			if (chromosome.getConnections().isEmpty()) {
				return 0f;
			}

			final RecurrentNetwork network = buildNetwork(chromosome);
			final Integer outputNodeIndex = chromosome.getOutputNodeIds().getFirst();

			float cumulativeError = 0.0F;
			for (final float startPosition : START_POSITIONS) {
				cumulativeError += simulateEpisode(network, outputNodeIndex, startPosition, verbose);
			}

			final float maxScore = START_POSITIONS.size() * HORIZON_STEPS * 5.0f;
			return Math.max(0.0f, maxScore - cumulativeError);
		};
	}
	// end::control_fitness[]

	private static float simulateEpisode(final RecurrentNetwork network, final Integer outputNodeIndex,
			final float startPosition, final boolean verbose) {
		float position = startPosition;
		float velocity = 0.0F;
		float episodeError = 0.0F;

		network.resetState();

		for (int step = 0; step < HORIZON_STEPS; step++) {
			final Map<Integer, Float> outputs = network.step(Map.of(0, normalizedPosition(position), 1, 1.0f));
			float thrust = outputs.getOrDefault(outputNodeIndex, 0.0f);
			thrust = clamp(thrust, MAX_THRUST);

			velocity += thrust * DT;
			position += velocity * DT;

			final float error = Math.abs(position - TARGET_POSITION);
			episodeError += error;

			if (verbose) {
				logger.info("start={} step={} pos={} vel={} thrust={}", startPosition, step, position, velocity, thrust);
			}
		}

		return episodeError;
	}

	private static RecurrentNetwork buildNetwork(final NeatChromosome chromosome) {
		final Set<Integer> inputIndices = Set.copyOf(chromosome.getInputNodeIds());
		final Set<Integer> outputIndices = Set.copyOf(chromosome.getOutputNodeIds());
		final List<Connection> connections = chromosome.getConnections();

		return new RecurrentNetwork(inputIndices, outputIndices, connections, Activations.tanhFloat, 16, 1e-4f, 0.0f);
	}

	private static float normalizedPosition(final float position) {
		return clamp(position / POSITION_NORMALIZER, 1.0f);
	}

	private static float clamp(final float value, final float limit) {
		return Math.max(-limit, Math.min(limit, value));
	}

	private static void describeBestController(final NeatChromosome chromosome) {
		final RecurrentNetwork network = buildNetwork(chromosome);
		final Integer outputNodeIndex = chromosome.getOutputNodeIds().getFirst();

		for (final float startPosition : START_POSITIONS) {
			simulateEpisode(network, outputNodeIndex, startPosition, true);
		}
	}
}
