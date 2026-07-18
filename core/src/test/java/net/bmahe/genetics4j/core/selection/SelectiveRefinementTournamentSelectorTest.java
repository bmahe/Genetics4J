package net.bmahe.genetics4j.core.selection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.random.RandomGenerator;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.Individual;
import net.bmahe.genetics4j.core.Population;
import net.bmahe.genetics4j.core.chromosomes.Chromosome;
import net.bmahe.genetics4j.core.chromosomes.IntChromosome;
import net.bmahe.genetics4j.core.spec.EAConfiguration;
import net.bmahe.genetics4j.core.spec.Optimization;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableBitChromosomeSpec;
import net.bmahe.genetics4j.core.spec.combination.SinglePointCrossover;
import net.bmahe.genetics4j.core.spec.selection.RandomSelection;
import net.bmahe.genetics4j.core.spec.selection.SelectiveRefinementTournament;
import net.bmahe.genetics4j.core.spec.selection.Tournament;
import net.bmahe.genetics4j.core.termination.Terminations;

public class SelectiveRefinementTournamentSelectorTest {

	private final EAConfiguration<Double> SIMPLE_MAXIMIZING_EA_CONFIGURATION = new EAConfiguration.Builder<Double>()
			.addChromosomeSpecs(ImmutableBitChromosomeSpec.of(3))
			.parentSelectionPolicy(RandomSelection.build())
			.combinationPolicy(SinglePointCrossover.build())
			.fitness((genoType) -> genoType.hashCode() / Double.MAX_VALUE * 10.0)
			.termination(Terminations.ofMaxGeneration(100))
			.build();

	@Test
	public void constructorRequiresSelectiveRefinementTournament() {
		final RandomGenerator randomGenerator = new Random();
		assertThrows(
				NullPointerException.class,
					() -> new SelectiveRefinementTournamentSelector<Double>(null, randomGenerator));
	}

	@Test
	public void constructorRequiresRandomGenerator() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		assertThrows(
				NullPointerException.class,
					() -> new SelectiveRefinementTournamentSelector<Double>(tournament, null));
	}

	@Test
	public void randomIndividualRequiresPopulation() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final List<Double> fitnessScore = List.of(1.0, 2.0, 3.0);

		assertThrows(NullPointerException.class, () -> selector.randomIndividual(null, fitnessScore));
	}

	@Test
	public void randomIndividualRequiresFitnessScore() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final List<Genotype> population = createTestPopulation(3);

		assertThrows(NullPointerException.class, () -> selector.randomIndividual(population, null));
	}

	@Test
	public void randomIndividualRequiresNonEmptyFitnessScore() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final List<Genotype> population = createTestPopulation(3);
		final List<Double> fitnessScore = List.of();

		assertThrows(IllegalArgumentException.class, () -> selector.randomIndividual(population, fitnessScore));
	}

	@Test
	public void randomIndividualRequiresMatchingSizes() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final List<Genotype> population = createTestPopulation(3);
		final List<Double> fitnessScore = List.of(1.0, 2.0); // Size mismatch

		assertThrows(IllegalArgumentException.class, () -> selector.randomIndividual(population, fitnessScore));
	}

	@Test
	public void randomIndividualReturnsValidIndividual() {
		final RandomGenerator mockRandom = mock(RandomGenerator.class);
		when(mockRandom.nextInt(3)).thenReturn(1);

		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				mockRandom);
		final List<Genotype> population = createTestPopulation(3);
		final List<Double> fitnessScore = List.of(10.0, 20.0, 30.0);

		final Individual<Double> result = selector.randomIndividual(population, fitnessScore);

		assertNotNull(result);
		assertEquals(population.get(1), result.genotype());
		assertEquals(20.0, result.fitness());
	}

	@Test
	public void selectForFitnessRequiresNonNullPopulation() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final Comparator<Individual<Double>> fitnessComparator = Comparator.comparing(Individual::fitness);
		final List<Double> fitnessScore = List.of(1.0, 2.0, 3.0);

		assertThrows(
				NullPointerException.class,
					() -> selector
							.selectForFitness(SIMPLE_MAXIMIZING_EA_CONFIGURATION, fitnessComparator, 2, null, fitnessScore));
	}

	@Test
	public void selectForFitnessRequiresNonNullFitnessScore() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final Comparator<Individual<Double>> fitnessComparator = Comparator.comparing(Individual::fitness);
		final List<Genotype> population = createTestPopulation(3);

		assertThrows(
				NullPointerException.class,
					() -> selector
							.selectForFitness(SIMPLE_MAXIMIZING_EA_CONFIGURATION, fitnessComparator, 2, population, null));
	}

	@Test
	public void selectForFitnessRequiresNonEmptyFitnessScore() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final Comparator<Individual<Double>> fitnessComparator = Comparator.comparing(Individual::fitness);
		final List<Genotype> population = createTestPopulation(3);
		final List<Double> fitnessScore = List.of();

		assertThrows(
				IllegalArgumentException.class,
					() -> selector.selectForFitness(
							SIMPLE_MAXIMIZING_EA_CONFIGURATION,
								fitnessComparator,
								2,
								population,
								fitnessScore));
	}

	@Test
	public void selectForFitnessSelectsBestFromTournament() {
		final RandomGenerator mockRandom = mock(RandomGenerator.class);
		when(mockRandom.nextInt(anyInt())).thenReturn(1, 3); // Select indices 1 and 3 for tournament

		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				mockRandom);
		final Comparator<Individual<Double>> fitnessComparator = Comparator.comparing(Individual::fitness);
		final List<Genotype> population = createTestPopulation(5);
		final List<Double> fitnessScore = List.of(10.0, 20.0, 30.0, 40.0, 50.0);

		final Individual<Double> result = selector
				.selectForFitness(SIMPLE_MAXIMIZING_EA_CONFIGURATION, fitnessComparator, 2, population, fitnessScore);

		assertNotNull(result);
		// Should select the individual with higher fitness (index 3, fitness 40.0)
		assertEquals(population.get(3), result.genotype());
		assertEquals(40.0, result.fitness());
	}

	@Test
	public void selectForRefinementRequiresRefinementComparator() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final Individual<Double> candidateA = Individual.of(createTestPopulation(1).getFirst(), 10.0);
		final Individual<Double> candidateB = Individual.of(createTestPopulation(1).getFirst(), 20.0);

		assertThrows(NullPointerException.class, () -> selector.selectForRefinement(null, candidateA, candidateB));
	}

	@Test
	public void selectForRefinementRequiresCandidateA() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final Comparator<Individual<Double>> refinementComparator = Comparator.comparing(Individual::fitness);
		final Individual<Double> candidateB = Individual.of(createTestPopulation(1).getFirst(), 20.0);

		assertThrows(
				NullPointerException.class,
					() -> selector.selectForRefinement(refinementComparator, null, candidateB));
	}

	@Test
	public void selectForRefinementRequiresCandidateB() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final Comparator<Individual<Double>> refinementComparator = Comparator.comparing(Individual::fitness);
		final Individual<Double> candidateA = Individual.of(createTestPopulation(1).getFirst(), 10.0);

		assertThrows(
				NullPointerException.class,
					() -> selector.selectForRefinement(refinementComparator, candidateA, null));
	}

	@Test
	public void selectForRefinementSelectsCandidateAWhenBetter() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final Comparator<Individual<Double>> refinementComparator = Comparator.comparing(Individual::fitness);
		final Individual<Double> candidateA = Individual.of(createTestPopulation(1).getFirst(), 30.0);
		final Individual<Double> candidateB = Individual.of(createTestPopulation(1).getFirst(), 20.0);

		final Individual<Double> result = selector.selectForRefinement(refinementComparator, candidateA, candidateB);

		assertEquals(candidateA, result);
	}

	@Test
	public void selectForRefinementSelectsCandidateBWhenBetter() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final Comparator<Individual<Double>> refinementComparator = Comparator.comparing(Individual::fitness);
		final Individual<Double> candidateA = Individual.of(createTestPopulation(1).getFirst(), 10.0);
		final Individual<Double> candidateB = Individual.of(createTestPopulation(1).getFirst(), 30.0);

		final Individual<Double> result = selector.selectForRefinement(refinementComparator, candidateA, candidateB);

		assertEquals(candidateB, result);
	}

	@Test
	public void selectForRefinementRandomlySelectsWhenEqual() {
		final RandomGenerator mockRandom = mock(RandomGenerator.class);
		when(mockRandom.nextFloat()).thenReturn(0.3f); // Less than 0.5, should select candidateA

		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				mockRandom);
		final Comparator<Individual<Double>> refinementComparator = Comparator.comparing(Individual::fitness);
		final Individual<Double> candidateA = Individual.of(createTestPopulation(1).getFirst(), 20.0);
		final Individual<Double> candidateB = Individual.of(createTestPopulation(1).getFirst(), 20.0);

		final Individual<Double> result = selector.selectForRefinement(refinementComparator, candidateA, candidateB);

		assertEquals(candidateA, result);
	}

	@Test
	public void selectForRefinementRandomlySelectsWhenEqualHighValue() {
		final RandomGenerator mockRandom = mock(RandomGenerator.class);
		when(mockRandom.nextFloat()).thenReturn(0.7f); // Greater than 0.5, should select candidateB

		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				mockRandom);
		final Comparator<Individual<Double>> refinementComparator = Comparator.comparing(Individual::fitness);
		final Individual<Double> candidateA = Individual.of(createTestPopulation(1).getFirst(), 20.0);
		final Individual<Double> candidateB = Individual.of(createTestPopulation(1).getFirst(), 20.0);

		final Individual<Double> result = selector.selectForRefinement(refinementComparator, candidateA, candidateB);

		assertEquals(candidateB, result);
	}

	@Test
	public void selectRequiresNonNullEAConfiguration() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final List<Genotype> population = createTestPopulation(5);
		final List<Double> fitnessScore = List.of(10.0, 20.0, 30.0, 40.0, 50.0);

		assertThrows(NullPointerException.class, () -> selector.select(null, 0L, 3, population, fitnessScore));
	}

	@Test
	public void selectRequiresNonNullPopulation() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final List<Double> fitnessScore = List.of(10.0, 20.0, 30.0, 40.0, 50.0);

		assertThrows(
				NullPointerException.class,
					() -> selector.select(SIMPLE_MAXIMIZING_EA_CONFIGURATION, 0L, 3, null, fitnessScore));
	}

	@Test
	public void selectRequiresNonNullFitnessScore() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final List<Genotype> population = createTestPopulation(5);

		assertThrows(
				NullPointerException.class,
					() -> selector.select(SIMPLE_MAXIMIZING_EA_CONFIGURATION, 0L, 3, population, null));
	}

	@Test
	public void selectRequiresNonNegativeGeneration() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final List<Genotype> population = createTestPopulation(5);
		final List<Double> fitnessScore = List.of(10.0, 20.0, 30.0, 40.0, 50.0);

		assertThrows(
				IllegalArgumentException.class,
					() -> selector.select(SIMPLE_MAXIMIZING_EA_CONFIGURATION, -1L, 3, population, fitnessScore));
	}

	@Test
	public void selectRequiresPositiveNumIndividuals() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final List<Genotype> population = createTestPopulation(5);
		final List<Double> fitnessScore = List.of(10.0, 20.0, 30.0, 40.0, 50.0);

		assertThrows(
				IllegalArgumentException.class,
					() -> selector.select(SIMPLE_MAXIMIZING_EA_CONFIGURATION, 0L, 0, population, fitnessScore));
	}

	@Test
	public void selectRequiresMatchingPopulationAndFitnessSize() {
		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				new Random());
		final List<Genotype> population = createTestPopulation(5);
		final List<Double> fitnessScore = List.of(10.0, 20.0, 30.0); // Size mismatch

		assertThrows(
				IllegalArgumentException.class,
					() -> selector.select(SIMPLE_MAXIMIZING_EA_CONFIGURATION, 0L, 3, population, fitnessScore));
	}

	@Test
	public void selectWithRefinementApplied() {
		final RandomGenerator mockRandom = mock(RandomGenerator.class);
		// Each tournament needs 2 random indices, we need 6 tournaments total (2 per selection, 3 selections) Tournament
		// 1: indices 1(20.0), 3(40.0) -> max is 40.0 Tournament 2: indices 2(30.0), 0(10.0) -> max is 30.0 Refinement
		// selects lower fitness: 30.0 (refined selection) Tournament 3: indices 1(20.0), 4(50.0) -> max is 50.0
		// Tournament 4: indices 2(30.0), 1(20.0) -> max is 30.0 Refinement selects lower fitness: 30.0 (refined
		// selection) Tournament 5: indices 0(10.0), 3(40.0) -> max is 40.0 Tournament 6: indices 1(20.0), 2(30.0) -> max
		// is 30.0 Refinement selects lower fitness: 30.0 (refined selection)
		when(mockRandom.nextInt(anyInt())).thenReturn(1, 3, 2, 0, 1, 4, 2, 1, 0, 3, 1, 2);
		when(mockRandom.nextFloat()).thenReturn(0.3f, 0.3f, 0.3f); // Apply refinement (< 0.5)

		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing((Individual<Double> ind) -> ind.fitness()).reversed()) // Prefer
																																					// lower
																																					// fitness
																																					// for
																																					// refinement
				.refinementRatio(1.0f) // Always apply refinement
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				mockRandom);
		final List<Genotype> population = createTestPopulation(5);
		final List<Double> fitnessScore = List.of(10.0, 20.0, 30.0, 40.0, 50.0);

		final Population<Double> result = selector
				.select(SIMPLE_MAXIMIZING_EA_CONFIGURATION, 0L, 3, population, fitnessScore);

		assertNotNull(result);
		assertEquals(3, result.size());
		// With refinement always applied and reversed comparator, lower fitness values are preferred
		assertEquals(30.0, result.getFitness(0)); // Refinement chooses 30.0 over 40.0
		assertEquals(30.0, result.getFitness(1)); // Refinement chooses 30.0 over 50.0
		assertEquals(30.0, result.getFitness(2)); // Refinement chooses 30.0 over 40.0
	}

	@Test
	public void selectWithoutRefinement() {
		final RandomGenerator mockRandom = mock(RandomGenerator.class);
		// Each tournament needs 2 random indices, we need 6 tournaments total (2 per selection, 3 selections) Tournament
		// 1: indices 1(20.0), 3(40.0) -> max is 40.0 (fitness selection) Tournament 2: indices 2(30.0), 0(10.0) -> max is
		// 30.0 (fitness selection) No refinement: fitness selects 40.0 (higher fitness wins) Tournament 3: indices
		// 1(20.0), 4(50.0) -> max is 50.0 (fitness selection) Tournament 4: indices 2(30.0), 0(10.0) -> max is 30.0
		// (fitness selection) No refinement: fitness selects 50.0 (higher fitness wins) Tournament 5: indices 1(20.0),
		// 2(30.0) -> max is 30.0 (fitness selection) Tournament 6: indices 3(40.0), 4(50.0) -> max is 50.0 (fitness
		// selection) No refinement: fitness selects 50.0 (higher fitness wins)
		when(mockRandom.nextInt(anyInt())).thenReturn(1, 3, 2, 0, 1, 4, 2, 0, 1, 2, 3, 4);
		when(mockRandom.nextFloat()).thenReturn(0.7f, 0.7f, 0.7f); // Don't apply refinement (> 0.5)

		final SelectiveRefinementTournament<Double> tournament = new SelectiveRefinementTournament.Builder<Double>()
				.tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing((Individual<Double> ind) -> ind.fitness()).reversed()) // Prefer
																																					// lower
																																					// fitness
																																					// for
																																					// refinement
				.refinementRatio(0.5f) // 50% chance of refinement
				.build();
		final SelectiveRefinementTournamentSelector<Double> selector = new SelectiveRefinementTournamentSelector<>(
				tournament,
				mockRandom);
		final List<Genotype> population = createTestPopulation(5);
		final List<Double> fitnessScore = List.of(10.0, 20.0, 30.0, 40.0, 50.0);

		final Population<Double> result = selector
				.select(SIMPLE_MAXIMIZING_EA_CONFIGURATION, 0L, 3, population, fitnessScore);

		assertNotNull(result);
		assertEquals(3, result.size());
		// Without refinement, fitness-based tournament should select higher fitness
		assertEquals(40.0, result.getFitness(0)); // Fitness tournament selects 40.0 over 30.0
		assertEquals(50.0, result.getFitness(1)); // Fitness tournament selects 50.0 over 30.0
		assertEquals(50.0, result.getFitness(2)); // Fitness tournament selects 50.0 over 30.0
	}

	@Test
	public void selectWithMinimization() {
		final RandomGenerator mockRandom = mock(RandomGenerator.class);
		// Each tournament needs 2 random indices, we need 4 tournaments total (2 per selection, 2 selections) With
		// MINIMIZE: fitness comparator is reversed, so lower fitness values win Tournament 1: indices 1(20.0), 3(40.0) ->
		// min is 20.0 (minimization selection) Tournament 2: indices 2(30.0), 4(50.0) -> min is 30.0 (minimization
		// selection) No refinement: fitness selects 20.0 (lower fitness wins in minimization) Tournament 3: indices
		// 0(10.0), 2(30.0) -> min is 10.0 (minimization selection) Tournament 4: indices 1(20.0), 4(50.0) -> min is 20.0
		// (minimization selection) No refinement: fitness selects 10.0 (lower fitness wins in minimization)
		when(mockRandom.nextInt(anyInt())).thenReturn(1, 3, 2, 4, 0, 2, 1, 4);
		when(mockRandom.nextFloat()).thenReturn(0.7f, 0.7f); // Don't apply refinement

		final EAConfiguration<Double> minimizingConfig = new EAConfiguration.Builder<Double>()
				.from(SIMPLE_MAXIMIZING_EA_CONFIGURATION)
				.optimization(Optimization.MINIMIZE)
				.build();

		final var tournament = new SelectiveRefinementTournament.Builder<Double>().tournament(Tournament.of(2))
				.refinementComparator(Comparator.comparing(Individual::fitness))
				.refinementRatio(0.5f)
				.build();
		final var selector = new SelectiveRefinementTournamentSelector<>(tournament, mockRandom);
		final List<Genotype> population = createTestPopulation(5);
		final List<Double> fitnessScore = List.of(10.0, 20.0, 30.0, 40.0, 50.0);

		final Population<Double> result = selector.select(minimizingConfig, 0L, 2, population, fitnessScore);

		assertNotNull(result);
		assertEquals(2, result.size());
		// With minimization, tournament should select lower fitness values
		assertEquals(20.0, result.getFitness(0)); // Minimization tournament selects 20.0 over 30.0
		assertEquals(10.0, result.getFitness(1)); // Minimization tournament selects 10.0 over 20.0
	}

	private List<Genotype> createTestPopulation(int size) {
		final List<Genotype> population = new ArrayList<>();
		for (int i = 0; i < size; i++) {
			final IntChromosome intChromosome = new IntChromosome(4, 0, 10, new int[] { i, i + 1, i + 2, i + 3 });
			final Genotype genotype = new Genotype(new Chromosome[] { intChromosome });
			population.add(genotype);
		}
		return population;
	}
}