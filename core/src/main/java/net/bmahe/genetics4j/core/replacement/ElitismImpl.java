package net.bmahe.genetics4j.core.replacement;

import java.util.List;
import java.util.Objects;


import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.Population;
import net.bmahe.genetics4j.core.selection.Selector;
import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;
import net.bmahe.genetics4j.core.spec.replacement.Elitism;

public class ElitismImpl<T extends Comparable<T>> implements ReplacementStrategyImplementor<T> {
	public static final Logger logger = LogManager.getLogger(ElitismImpl.class);

	private final Elitism elitismSpec;
	private final Selector<T> offspringSelector;
	private final Selector<T> survivorSelector;

	public ElitismImpl(final Elitism _elistismSpec,
			final Selector<T> _offspringSelector,
			final Selector<T> _survivorSelector) {
		Objects.requireNonNull(_elistismSpec);
		Objects.requireNonNull(_offspringSelector);
		Objects.requireNonNull(_survivorSelector);

		this.elitismSpec = _elistismSpec;
		this.offspringSelector = _offspringSelector;
		this.survivorSelector = _survivorSelector;
	}

	@Override
	public Population<T> select(final AbstractEAConfiguration<T> eaConfiguration, final long generation,
			final int numIndividuals, final List<Genotype> population, final List<T> populationScores,
			final List<Genotype> offsprings, final List<T> offspringScores) {
		Objects.requireNonNull(eaConfiguration);
		Validate.isTrue(generation >= 0);
		Validate.isTrue(numIndividuals > 0);
		Objects.requireNonNull(population);
		Objects.requireNonNull(populationScores);
		Validate.isTrue(population.size() == populationScores.size());
		Objects.requireNonNull(offsprings);
		Objects.requireNonNull(offspringScores);
		Validate.isTrue(offsprings.size() == offspringScores.size());
		Validate.isTrue(elitismSpec.atLeastNumOffsprings() + elitismSpec.atLeastNumSurvivors() <= numIndividuals);

		final int scaledOffspring = (int) (elitismSpec.offspringRatio() * numIndividuals);
		final int offspringNeeded = Math.max(scaledOffspring, elitismSpec.atLeastNumOffsprings());
		final int survivorNeeded = numIndividuals - offspringNeeded;

		final int adjustedOffspringNeeded;
		final int adjustedSurvivorNeeded;
		if (survivorNeeded < elitismSpec.atLeastNumSurvivors()) {
			// Alternatively, it could be numIndividuals - elitismSpec.atLeastNumSurvivors()
			adjustedOffspringNeeded = offspringNeeded - (elitismSpec.atLeastNumSurvivors() - survivorNeeded);
			adjustedSurvivorNeeded = elitismSpec.atLeastNumSurvivors();
		} else {
			adjustedOffspringNeeded = offspringNeeded;
			adjustedSurvivorNeeded = survivorNeeded;
		}

		logger.debug(
				"We have {} individuals requested and an offspring ratio of {}. Survivors:{}, Offsprings:{}",
					numIndividuals,
					elitismSpec.offspringRatio(),
					adjustedSurvivorNeeded,
					adjustedOffspringNeeded);

		final Population<T> selected = new Population<>();

		logger.info("Selecting {} offsprings", adjustedOffspringNeeded);
		final Population<T> selectedOffspring = offspringSelector
				.select(eaConfiguration, generation, adjustedOffspringNeeded, offsprings, offspringScores);
		selected.addAll(selectedOffspring);

		logger.info("Selecting {} survivors", adjustedSurvivorNeeded);
		final Population<T> selectedSurvivors = survivorSelector
				.select(eaConfiguration, generation, adjustedSurvivorNeeded, population, populationScores);
		selected.addAll(selectedSurvivors);

		return selected;
	}
}