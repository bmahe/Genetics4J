package net.bmahe.genetics4j.core.evolutionlisteners;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.IntStream;

import org.apache.commons.lang3.Validate;

import net.bmahe.genetics4j.core.Genotype;

/**
 * A simple default evolution listener that outputs progress to System.out
 * without requiring external logging dependencies.
 *
 * <p>
 * This implementation provides basic evolution monitoring by displaying
 * generation information, population size,
 * and the best performing individuals based on fitness comparison. It's
 * designed as a zero-dependency alternative
 * to logging-based listeners for users who want immediate feedback without
 * setting up logging frameworks.
 *
 * <p>
 * Features:
 * <ul>
 * <li>Zero external dependencies - uses System.out for output</li>
 * <li>Works with any Comparable fitness type</li>
 * <li>Configurable number of top individuals to display</li>
 * <li>Optional generation skipping for reduced output frequency</li>
 * <li>Customizable genotype pretty-printing</li>
 * <li>Thread-safe implementation</li>
 * </ul>
 *
 * <p>
 * Example usage:
 * 
 * <pre>{@code
 * // Basic usage - shows best individual each generation
 * EvolutionListener<Double> listener = new DefaultEvolutionListener<>();
 *
 * // Show top 3 individuals every 10 generations
 * EvolutionListener<Double> listener = new DefaultEvolutionListener<>(3, 10);
 *
 * // With custom genotype formatter
 * EvolutionListener<Double> listener = new DefaultEvolutionListener<>(1,
 * 		0,
 * 		genotype -> "Custom: " + genotype.toString());
 * }</pre>
 *
 * @param <T> the type of fitness values, must be Comparable
 */
public class DefaultEvolutionListener<T extends Comparable<T>> implements EvolutionListener<T> {

	private final int topN;
	private final int skipN;
	private final Comparator<T> comparator;
	private final Function<Genotype, String> prettyPrinter;

	/**
	 * Creates a default evolution listener that shows the best individual each
	 * generation.
	 */
	public DefaultEvolutionListener() {
		this(1, 0, null, null);
	}

	/**
	 * Creates a default evolution listener that shows the top N individuals each
	 * generation.
	 *
	 * @param topN the number of top individuals to display (must be positive)
	 */
	public DefaultEvolutionListener(final int topN) {
		this(topN, 0, null, null);
	}

	/**
	 * Creates a default evolution listener with generation skipping.
	 *
	 * @param topN  the number of top individuals to display (must be positive)
	 * @param skipN the number of generations to skip between outputs (0 = no
	 *              skipping)
	 */
	public DefaultEvolutionListener(final int topN, final int skipN) {
		this(topN, skipN, null, null);
	}

	/**
	 * Creates a default evolution listener with custom genotype formatting.
	 *
	 * @param topN          the number of top individuals to display (must be
	 *                      positive)
	 * @param prettyPrinter function to format genotypes for display (null uses
	 *                      toString())
	 */
	public DefaultEvolutionListener(final int topN, final Function<Genotype, String> prettyPrinter) {
		this(topN, 0, null, prettyPrinter);
	}

	/**
	 * Creates a fully configurable default evolution listener.
	 *
	 * @param topN          the number of top individuals to display (must be
	 *                      positive)
	 * @param skipN         the number of generations to skip between outputs (0 =
	 *                      no skipping)
	 * @param comparator    custom comparator for fitness values (null uses natural
	 *                      ordering)
	 * @param prettyPrinter function to format genotypes for display (null uses
	 *                      toString())
	 */
	public DefaultEvolutionListener(final int topN, final int skipN, final Comparator<T> comparator,
			final Function<Genotype, String> prettyPrinter) {
		Validate.isTrue(topN > 0, "topN must be positive");
		Validate.isTrue(skipN >= 0, "skipN must be non-negative");

		this.topN = topN;
		this.skipN = skipN;
		this.comparator = comparator != null ? comparator : Comparator.naturalOrder();
		this.prettyPrinter = prettyPrinter != null ? prettyPrinter : Genotype::toString;
	}

	@Override
	public void onEvolution(final long generation, final List<Genotype> population, final List<T> fitness,
			final boolean isDone) {
		Objects.requireNonNull(population, "population cannot be null");
		Objects.requireNonNull(fitness, "fitness cannot be null");

		if (skipN > 0 && generation % (skipN + 1) != 0) {
			return;
		}

		final String status = isDone ? " (COMPLETED)" : "";
		System.out.printf("%s - [%s] - Generation %d: Population size: %d%s%n",
				LocalDateTime.now(),
				Thread.currentThread()
						.getName(),
				generation,
				population.size(),
				status);

		if (fitness.isEmpty()) {
			System.out.println("  No individuals to display");
			return;
		}

		final int displayCount = Math.min(topN, fitness.size());

		if (displayCount == 1) {
			System.out.println("\tBest individual:");
		} else {
			System.out.printf("\tTop %d individuals:%n", displayCount);
		}

		IntStream.range(0, fitness.size())
				.boxed()
				.sorted((a, b) -> comparator.reversed()
						.compare(fitness.get(a), fitness.get(b)))
				.limit(displayCount)
				.forEach(index -> {
					final T fitnessValue = fitness.get(index);
					final String genotypeStr = prettyPrinter.apply(population.get(index));
					System.out.printf("\t\tFitness: %s -> %s%n", fitnessValue, genotypeStr);
				});

		if (isDone) {
			System.out.println("Evolution completed successfully!");
		}
	}
}