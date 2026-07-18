package net.bmahe.genetics4j.neat.combination.parentcompare;

import java.util.Objects;

import net.bmahe.genetics4j.neat.chromosomes.NeatChromosome;
import net.bmahe.genetics4j.neat.spec.combination.parentcompare.FitnessComparison;
import net.bmahe.genetics4j.neat.spec.combination.parentcompare.ParentComparisonPolicy;

public class FitnessComparisonHandler implements ParentComparisonHandler {

	@Override
	public boolean canHandle(final ParentComparisonPolicy parentComparisonPolicy) {
		Objects.requireNonNull(parentComparisonPolicy);

		return parentComparisonPolicy instanceof FitnessComparison;
	}

	@Override
	public ChosenOtherChromosome compare(final ParentComparisonPolicy parentComparisonPolicy, final NeatChromosome first,
			final NeatChromosome second, final int fitnessComparison) {
		Objects.requireNonNull(parentComparisonPolicy);
		Objects.requireNonNull(first);
		Objects.requireNonNull(second);

		if (fitnessComparison < 0) {
			return new ChosenOtherChromosome(second, first);
		}

		return new ChosenOtherChromosome(first, second);
	}
}