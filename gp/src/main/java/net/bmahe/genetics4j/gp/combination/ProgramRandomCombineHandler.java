package net.bmahe.genetics4j.gp.combination;

import java.util.Objects;
import java.util.random.RandomGenerator;


import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.bmahe.genetics4j.core.combination.ChromosomeCombinator;
import net.bmahe.genetics4j.core.combination.ChromosomeCombinatorHandler;
import net.bmahe.genetics4j.core.combination.ChromosomeCombinatorResolver;
import net.bmahe.genetics4j.core.spec.chromosome.ChromosomeSpec;
import net.bmahe.genetics4j.core.spec.combination.CombinationPolicy;
import net.bmahe.genetics4j.gp.spec.chromosome.ProgramTreeChromosomeSpec;
import net.bmahe.genetics4j.gp.spec.combination.ProgramRandomCombine;

public class ProgramRandomCombineHandler<T extends Comparable<T>> implements ChromosomeCombinatorHandler<T> {
	public static final Logger logger = LogManager.getLogger(ProgramRandomCombineHandler.class);

	final RandomGenerator randomGenerator;

	public ProgramRandomCombineHandler(final RandomGenerator _randomGenerator) {
		Objects.requireNonNull(_randomGenerator);

		this.randomGenerator = _randomGenerator;
	}

	@Override
	public boolean canHandle(final ChromosomeCombinatorResolver<T> chromosomeCombinatorResolver,
			final CombinationPolicy combinationPolicy, final ChromosomeSpec chromosome) {
		Objects.requireNonNull(chromosomeCombinatorResolver);
		Objects.requireNonNull(combinationPolicy);
		Objects.requireNonNull(chromosome);

		return combinationPolicy instanceof ProgramRandomCombine && chromosome instanceof ProgramTreeChromosomeSpec;
	}

	@Override
	public ChromosomeCombinator<T> resolve(final ChromosomeCombinatorResolver<T> chromosomeCombinatorResolver,
			final CombinationPolicy combinationPolicy, final ChromosomeSpec chromosomeSpec) {
		Objects.requireNonNull(chromosomeCombinatorResolver);
		Objects.requireNonNull(combinationPolicy);
		Objects.requireNonNull(chromosomeSpec);
		Validate.isInstanceOf(
				ProgramTreeChromosomeSpec.class,
					chromosomeSpec,
					"This combinator does not support chromosome specs %s",
					chromosomeSpec);

		final ProgramTreeChromosomeSpec programTreeChromosomeSpec = (ProgramTreeChromosomeSpec) chromosomeSpec;

		return new ProgramChromosomeCombinator<>(randomGenerator);
	}
}