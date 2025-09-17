package net.bmahe.genetics4j.core.spec;

import net.bmahe.genetics4j.core.Population;

@FunctionalInterface
public interface PostEvaluationProcessor<T extends Comparable<T>> {

	Population<T> apply(long generation, Population<T> population);
}
