package net.bmahe.genetics4j.core.combination.multipointarithmetic;

import java.util.Objects;
import java.util.random.RandomGenerator;


import org.apache.commons.lang3.Validate;

import net.bmahe.genetics4j.core.combination.ChromosomeCombinator;
import net.bmahe.genetics4j.core.combination.ChromosomeCombinatorHandler;
import net.bmahe.genetics4j.core.combination.ChromosomeCombinatorResolver;
import net.bmahe.genetics4j.core.spec.chromosome.ChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.DoubleChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.FloatChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.IntChromosomeSpec;
import net.bmahe.genetics4j.core.spec.combination.CombinationPolicy;
import net.bmahe.genetics4j.core.spec.combination.MultiPointArithmetic;

public class MultiPointArithmeticCombinationHandler<T extends Comparable<T>> implements ChromosomeCombinatorHandler<T> {

	private final RandomGenerator randomGenerator;

	public MultiPointArithmeticCombinationHandler(final RandomGenerator _randomGenerator) {
		Objects.requireNonNull(_randomGenerator);

		this.randomGenerator = _randomGenerator;
	}

	@Override
	public boolean canHandle(final ChromosomeCombinatorResolver<T> chromosomeCombinatorResolver,
			final CombinationPolicy combinationPolicy, final ChromosomeSpec chromosome) {
		Objects.requireNonNull(chromosomeCombinatorResolver);
		Objects.requireNonNull(combinationPolicy);
		Objects.requireNonNull(chromosome);

		return combinationPolicy instanceof MultiPointArithmetic && (chromosome instanceof IntChromosomeSpec
				|| chromosome instanceof DoubleChromosomeSpec || chromosome instanceof FloatChromosomeSpec);
	}

	@Override
	public ChromosomeCombinator<T> resolve(final ChromosomeCombinatorResolver<T> chromosomeCombinatorResolver,
			final CombinationPolicy combinationPolicy, final ChromosomeSpec chromosome) {
		Objects.requireNonNull(chromosomeCombinatorResolver);
		Objects.requireNonNull(combinationPolicy);
		Objects.requireNonNull(chromosome);
		Validate.isInstanceOf(MultiPointArithmetic.class, combinationPolicy);

		if (chromosome instanceof IntChromosomeSpec) {
			return new IntChromosomeMultiPointArithmetic<>(randomGenerator, (MultiPointArithmetic) combinationPolicy);
		}

		if (chromosome instanceof DoubleChromosomeSpec) {
			return new DoubleChromosomeMultiPointArithmetic<>(randomGenerator, (MultiPointArithmetic) combinationPolicy);
		}

		if (chromosome instanceof FloatChromosomeSpec) {
			return new FloatChromosomeMultiPointArithmetic<>(randomGenerator, (MultiPointArithmetic) combinationPolicy);
		}

		throw new IllegalArgumentException("Could not handle chromosome " + chromosome);
	}

}