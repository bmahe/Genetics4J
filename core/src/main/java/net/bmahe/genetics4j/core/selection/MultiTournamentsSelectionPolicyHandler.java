package net.bmahe.genetics4j.core.selection;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;


import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.Individual;
import net.bmahe.genetics4j.core.Population;
import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;
import net.bmahe.genetics4j.core.spec.AbstractEAExecutionContext;
import net.bmahe.genetics4j.core.spec.selection.MultiTournaments;
import net.bmahe.genetics4j.core.spec.selection.SelectionPolicy;
import net.bmahe.genetics4j.core.spec.selection.Tournament;

public class MultiTournamentsSelectionPolicyHandler<T extends Comparable<T>> implements SelectionPolicyHandler<T> {
	public static final Logger logger = LogManager.getLogger(MultiTournamentsSelectionPolicyHandler.class);

	private final RandomGenerator randomGenerator;

	private List<Individual<T>> pickRandomCandidates(final RandomGenerator randomGenerator,
			final List<Genotype> population, final List<T> fitnessScore, final int numCandidates) {
		Objects.requireNonNull(randomGenerator);
		Objects.requireNonNull(population);
		Objects.requireNonNull(fitnessScore);
		Validate.isTrue(fitnessScore.isEmpty() == false, "fitnessScore cannot be empty");
		Validate.isTrue(numCandidates > 0);

		return randomGenerator.ints(0, fitnessScore.size())
				.boxed()
				.limit(numCandidates)
				.map(i -> Individual.of(population.get(i), fitnessScore.get(i)))
				.collect(Collectors.toList());
	}

	private Individual<T> runTournament(final Tournament<T> tournament, final List<Genotype> population,
			final List<T> fitnessScore, final List<Individual<T>> candidates) {
		Objects.requireNonNull(tournament);

		final Comparator<Individual<T>> comparator = tournament.comparator();

		return candidates.stream().max(comparator).get();
	}

	private Individual<T> runTournament(final RandomGenerator randomGenerator, final List<Tournament<T>> tournaments,
			final List<Genotype> population, final List<T> fitnessScore, final int tournamentIndex) {
		Objects.requireNonNull(tournaments);
		Objects.requireNonNull(population);
		Objects.requireNonNull(fitnessScore);
		Validate.isTrue(tournamentIndex < tournaments.size());
		Validate.isTrue(tournamentIndex >= 0);

		final Tournament<T> tournament = tournaments.get(tournamentIndex);
		final int numCandidates = tournament.numCandidates();

		List<Individual<T>> candidates;
		if (tournamentIndex == 0) {
			candidates = pickRandomCandidates(randomGenerator, population, fitnessScore, numCandidates);
		} else {
			candidates = new ArrayList<>();

			for (int i = 0; i < numCandidates; i++) {
				final Individual<T> candidate = runTournament(
						randomGenerator,
							tournaments,
							population,
							fitnessScore,
							tournamentIndex - 1);
				candidates.add(candidate);
			}
		}

		return runTournament(tournament, population, fitnessScore, candidates);

	}

	public MultiTournamentsSelectionPolicyHandler(final RandomGenerator _randomGenerator) {
		Objects.requireNonNull(_randomGenerator);

		this.randomGenerator = _randomGenerator;
	}

	@Override
	public boolean canHandle(final SelectionPolicy selectionPolicy) {
		Objects.requireNonNull(selectionPolicy);
		return selectionPolicy instanceof MultiTournaments;
	}

	@Override
	public Selector<T> resolve(final AbstractEAExecutionContext<T> eaExecutionContext,
			final AbstractEAConfiguration<T> eaConfiguration,
			final SelectionPolicyHandlerResolver<T> selectionPolicyHandlerResolver,
			final SelectionPolicy selectionPolicy) {
		Objects.requireNonNull(selectionPolicy);
		Validate.isInstanceOf(MultiTournaments.class, selectionPolicy);

		return new Selector<>() {

			@Override
			public Population<T> select(final AbstractEAConfiguration<T> eaConfiguration, final long generation,
					final int numIndividuals, final List<Genotype> population, final List<T> fitnessScore) {
				Objects.requireNonNull(eaConfiguration);
				Objects.requireNonNull(population);
				Objects.requireNonNull(fitnessScore);
				Validate.isTrue(numIndividuals > 0);
				Validate.isTrue(population.size() == fitnessScore.size());

				@SuppressWarnings("unchecked")
				final MultiTournaments<T> multiTournaments = (MultiTournaments<T>) selectionPolicy;
				final List<Tournament<T>> tournaments = multiTournaments.tournaments();

				logger.debug("Selecting {} individuals", numIndividuals);
				final Population<T> selectedIndividuals = new Population<>();
				while (selectedIndividuals.size() < numIndividuals) {
					final Individual<T> selectedIndividual = runTournament(
							randomGenerator,
								tournaments,
								population,
								fitnessScore,
								tournaments.size() - 1);
					selectedIndividuals.add(selectedIndividual);
				}

				return selectedIndividuals;
			}
		};
	}
}