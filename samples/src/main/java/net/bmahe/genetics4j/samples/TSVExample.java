package net.bmahe.genetics4j.samples;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.bmahe.genetics4j.core.EASystem;
import net.bmahe.genetics4j.core.EASystemFactory;
import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.chromosomes.Chromosome;
import net.bmahe.genetics4j.core.chromosomes.IntChromosome;
import net.bmahe.genetics4j.core.evolutionlisteners.EvolutionListeners;
import net.bmahe.genetics4j.core.spec.EAConfiguration;
import net.bmahe.genetics4j.core.spec.EAConfiguration.Builder;
import net.bmahe.genetics4j.core.spec.EAExecutionContext;
import net.bmahe.genetics4j.core.spec.EAExecutionContexts;
import net.bmahe.genetics4j.core.spec.EvolutionResult;
import net.bmahe.genetics4j.core.spec.Optimization;
import net.bmahe.genetics4j.core.spec.chromosome.IntChromosomeSpec;
import net.bmahe.genetics4j.core.spec.combination.EdgeRecombinationCrossover;
import net.bmahe.genetics4j.core.spec.combination.MultiCombinations;
import net.bmahe.genetics4j.core.spec.combination.OrderCrossover;
import net.bmahe.genetics4j.core.spec.mutation.MultiMutations;
import net.bmahe.genetics4j.core.spec.mutation.SwapMutation;
import net.bmahe.genetics4j.core.spec.selection.MultiSelections;
import net.bmahe.genetics4j.core.spec.selection.RouletteWheel;
import net.bmahe.genetics4j.core.spec.selection.Tournament;
import net.bmahe.genetics4j.core.termination.Terminations;

public class TSVExample {

	public static final Logger logger = LogManager.getLogger(TSVExample.class);

	public static double distance(final Position pos1, final Position pos2) {
		final double xs = (pos2.x - pos1.x) * (pos2.x - pos1.x);
		final double ys = (pos2.y - pos1.y) * (pos2.y - pos1.y);

		return Math.sqrt(xs + ys);
	}

	public static void main(String[] args) {
		logger.trace("Input data: {}", Arrays.deepToString(args));

		final TSPLIBParser tsplibParser = new TSPLIBParser();
		TSPLIBProblem tsplibProblem = null;
		try {
			tsplibProblem = tsplibParser.parse(args[0]);
		} catch (IOException e) {
			logger.error("Could not parse {}", args[0], e);
			System.exit(-1);
		}

		final Random random = new Random();

		final List<Position> cities = tsplibProblem.cities;
		final int numCities = cities.size();

		// @formatter:off
		final Builder<Double> eaConfigurationBuilder = new EAConfiguration.Builder<Double>();
		eaConfigurationBuilder.chromosomeSpecs(IntChromosomeSpec.of(numCities, 0, numCities))
				.parentSelectionPolicy(
						MultiSelections.of(RouletteWheel.build(), Tournament.of(5)))
				.combinationPolicy(MultiCombinations.of(OrderCrossover.build(), EdgeRecombinationCrossover.build()))
				.mutationPolicies(MultiMutations.of(SwapMutation.of(0.05, (int) (numCities*0.20), false)))
				.optimization(Optimization.MINIMIZE)
				.fitness((genoType) -> {
					final IntChromosome intChromosome = genoType.getChromosome(0, IntChromosome.class);

					final Position firstCity = cities.get(intChromosome.getAllele(0));
					final Position lastCity = cities.get(intChromosome.getAllele(intChromosome.getNumAlleles() - 1));
					double cost = distance(lastCity, firstCity); // need to account for going back to the starting
																	// position

					for (int i = 0; i < intChromosome.getNumAlleles() - 1; i++) {
						final Position city1 = cities.get(intChromosome.getAllele(i));
						final Position city2 = cities.get(intChromosome.getAllele(i + 1));

						cost += distance(city1, city2);
					}

					return cost;
				})
				.termination(Terminations.ofStableFitness(100))
				.genotypeGenerator(() -> {
					final int[] values = random.ints(0, numCities).distinct().limit(numCities).toArray();

					final Chromosome chromosome = new IntChromosome(numCities, 0, numCities, values);
					return new Genotype(chromosome);
				});
		// @formatter:on
		final EAConfiguration<Double> eaConfiguration = eaConfigurationBuilder.build();

		final EAExecutionContext<Double> eaExecutionContext = EAExecutionContexts.<Double>forScalarFitness()
				.populationSize(500)
				.addEvolutionListeners(EvolutionListeners.ofLogTopN(logger,
						5,
						genotype -> genotype.toString()
								.substring(0, 200)))
				.build();

		final EASystem<Double> eaSystem = EASystemFactory.from(eaConfiguration, eaExecutionContext);

		final EvolutionResult<Double> evolutionResult = eaSystem.evolve();
		System.out.println("Best genotype: " + evolutionResult.bestGenotype());
	}
}