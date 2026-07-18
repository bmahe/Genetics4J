package net.bmahe.genetics4j.gp.selection;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;


import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.Individual;
import net.bmahe.genetics4j.core.Population;
import net.bmahe.genetics4j.core.selection.Selector;
import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;
import net.bmahe.genetics4j.core.spec.selection.SelectionPolicy;
import net.bmahe.genetics4j.core.spec.selection.Tournament;
import net.bmahe.genetics4j.core.util.IndividualUtils;
import net.bmahe.genetics4j.gp.spec.selection.DoubleTournament;

public class DoubleTournamentSelector<T extends Comparable<T>> implements Selector<T> {
	public static final Logger logger = LogManager.getLogger(DoubleTournamentSelector.class);

	private final SelectionPolicy selectionPolicy;
	private final RandomGenerator randomGenerator;

	public DoubleTournamentSelector(final SelectionPolicy _selectionPolicy, final RandomGenerator _randomGenerator) {
		Objects.requireNonNull(_selectionPolicy);
		Validate.isInstanceOf(DoubleTournament.class, _selectionPolicy);
		Objects.requireNonNull(_randomGenerator);

		this.selectionPolicy = _selectionPolicy;
		this.randomGenerator = _randomGenerator;
	}

	protected Individual<T> randomIndividual(final List<Genotype> population, final List<T> fitnessScore) {
		Objects.requireNonNull(population);
		Objects.requireNonNull(fitnessScore);
		Validate.isTrue(fitnessScore.isEmpty() == false, "Fitness score list cannot be empty");
		Validate.isTrue(population.size() == fitnessScore.size());

		final int candidateIndex = randomGenerator.nextInt(fitnessScore.size());
		return Individual.of(population.get(candidateIndex), fitnessScore.get(candidateIndex));

	}

	protected Individual<T> selectForFitness(final AbstractEAConfiguration<T> eaConfiguration,
			final Comparator<Individual<T>> fitnessComparator, final int numCandidates, final List<Genotype> population,
			final List<T> fitnessScore) {
		Objects.requireNonNull(population);
		Objects.requireNonNull(fitnessScore);
		Validate.isTrue(fitnessScore.isEmpty() == false, "Fitness score list cannot be empty");

		return IntStream.range(0, numCandidates)
				.boxed()
				.map(i -> randomIndividual(population, fitnessScore))
				.max(fitnessComparator::compare)
				.get();

	}

	protected Individual<T> parsimonyPick(final Comparator<Individual<T>> parsimonyComparator,
			final double parsimonyTournamentSize, final Individual<T> first, final Individual<T> second) {
		Objects.requireNonNull(parsimonyComparator);
		Validate.inclusiveBetween(0.0, 2.0, parsimonyTournamentSize);
		Objects.requireNonNull(first);
		Objects.requireNonNull(second);

		final int parsimonyCompared = parsimonyComparator.compare(first, second);

		Individual<T> selected = first;
		if (randomGenerator.nextDouble() < parsimonyTournamentSize / 2.0) {
			if (parsimonyCompared > 0) {
				selected = second;
			}
		} else {
			if (parsimonyCompared < 0) {
				selected = second;
			}
		}

		return selected;
	}

	@Override
	public Population<T> select(final AbstractEAConfiguration<T> eaConfiguration, final long generation,
			final int numIndividuals, final List<Genotype> population, final List<T> fitnessScore) {
		Objects.requireNonNull(eaConfiguration);
		Objects.requireNonNull(population);
		Objects.requireNonNull(fitnessScore);
		Validate.isTrue(generation >= 0);
		Validate.isTrue(numIndividuals > 0);
		Validate.isTrue(population.size() == fitnessScore.size());

		@SuppressWarnings("unchecked")
		final DoubleTournament<T> doubleTournament = (DoubleTournament<T>) selectionPolicy;
		final boolean doFitnessFirst = doubleTournament.doFitnessFirst();
		final Tournament<T> fitnessTournament = doubleTournament.fitnessTournament();
		final Comparator<Individual<T>> parsimonyComparator = doubleTournament.parsimonyComparator();
		final double parsimonyTournamentSize = doubleTournament.parsimonyTournamentSize();

		Validate.isTrue(
				(doFitnessFirst && parsimonyTournamentSize <= 2.0 && parsimonyTournamentSize >= 0.0)
						|| doFitnessFirst == false,
				"Parsimony tournament size must be between 0.0 and 2.0 when doing parsimony first");

		final Comparator<Individual<T>> fitnessComparator = IndividualUtils.fitnessBasedComparator(eaConfiguration);

		logger.debug("Selecting {} individuals", numIndividuals);

		final Population<T> selectedIndividuals = new Population<>();

		while (selectedIndividuals.size() < numIndividuals) {

			if (doFitnessFirst) {
				final Individual<T> first = selectForFitness(
						eaConfiguration,
							fitnessComparator,
							fitnessTournament.numCandidates(),
							population,
							fitnessScore);
				final Individual<T> second = selectForFitness(
						eaConfiguration,
							fitnessComparator,
							fitnessTournament.numCandidates(),
							population,
							fitnessScore);

				final Individual<T> selected = parsimonyPick(parsimonyComparator, parsimonyTournamentSize, first, second);

				selectedIndividuals.add(selected.genotype(), selected.fitness());
			} else {

				final int numberCandidatesFitness = fitnessTournament.numCandidates();
				final List<Individual<T>> candidatesFitness = new ArrayList<>(numberCandidatesFitness);

				for (int i = 0; i < numberCandidatesFitness; i++) {
					final Individual<T> first = randomIndividual(population, fitnessScore);
					final Individual<T> second = randomIndividual(population, fitnessScore);

					final Individual<T> selected = parsimonyPick(
							parsimonyComparator,
								parsimonyTournamentSize,
								first,
								second);

					candidatesFitness.add(selected);
				}

				final Individual<T> selected = candidatesFitness.stream()
						.max(fitnessComparator::compare)
						.get();

				selectedIndividuals.add(selected.genotype(), selected.fitness());
			}

		}

		return selectedIndividuals;
	}
}