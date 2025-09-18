package net.bmahe.genetics4j.core.util;

import java.util.Comparator;
import java.util.Objects;

import net.bmahe.genetics4j.core.Individual;
import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;

public class IndividualUtils {

	private IndividualUtils() {
	}

	public static <T extends Comparable<T>> Comparator<Individual<T>> fitnessBasedComparator(
			final AbstractEAConfiguration<T> eaConfiguration) {
		Objects.requireNonNull(eaConfiguration);

		final Comparator<Individual<T>> individualComparator = Comparator.comparing(Individual<T>::fitness);

		return switch (eaConfiguration.optimization()) {
			case MAXIMIZE -> individualComparator;
			case MINIMIZE -> individualComparator.reversed();
		};
	}
}