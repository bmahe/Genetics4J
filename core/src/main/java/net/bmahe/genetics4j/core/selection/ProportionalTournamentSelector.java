package net.bmahe.genetics4j.core.selection;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.Individual;
import net.bmahe.genetics4j.core.Population;
import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;
import net.bmahe.genetics4j.core.spec.selection.ProportionalTournament;
import net.bmahe.genetics4j.core.spec.selection.SelectionPolicy;

public class ProportionalTournamentSelector<T extends Comparable<T>> implements Selector<T> {
	final static public Logger logger = LogManager.getLogger(ProportionalTournamentSelector.class);

	private final SelectionPolicy selectionPolicy;
	private final RandomGenerator randomGenerator;

	public ProportionalTournamentSelector(final SelectionPolicy _selectionPolicy,
			final RandomGenerator _randomGenerator) {
		Objects.requireNonNull(_selectionPolicy);
		Validate.isInstanceOf(ProportionalTournament.class, _selectionPolicy);
		Objects.requireNonNull(_randomGenerator);

		this.selectionPolicy = _selectionPolicy;
		this.randomGenerator = _randomGenerator;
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
		final ProportionalTournament<T> proportionalTournament = (ProportionalTournament<T>) selectionPolicy;
		final Comparator<Individual<T>> firstComparator = proportionalTournament.firstComparator();
		final Comparator<Individual<T>> secondComparator = proportionalTournament.secondComparator();
		final int numCandidates = proportionalTournament.numCandidates();
		final double proportionFirst = proportionalTournament.proportionFirst();

		final Comparator<Individual<T>> firstComparatorOptimize = switch (eaConfiguration.optimization()) {
			case MAXIMIZE -> firstComparator;
			case MINIMIZE -> firstComparator.reversed();
		};

		final Comparator<Individual<T>> secondComparatorOptimize = switch (eaConfiguration.optimization()) {
			case MAXIMIZE -> secondComparator;
			case MINIMIZE -> secondComparator.reversed();
		};

		logger.debug("Selecting {} individuals", numIndividuals);

		final Population<T> selectedIndividuals = new Population<>();

		while (selectedIndividuals.size() < numIndividuals) {

			final Comparator<Individual<T>> comparator = randomGenerator.nextDouble() < proportionFirst
					? firstComparatorOptimize
					: secondComparatorOptimize;

			final Individual<T> selected = randomGenerator.ints(numCandidates, 0, population.size())
					.boxed()
					.map((i) -> Individual.of(population.get(i), fitnessScore.get(i)))
					.max(comparator)
					.get();

			selectedIndividuals.add(selected.genotype(), selected.fitness());
		}

		return selectedIndividuals;
	}
}