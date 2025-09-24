package net.bmahe.genetics4j.core.spec.selection;

import java.util.Comparator;
import java.util.function.Function;

import org.apache.commons.lang3.Validate;
import org.immutables.value.Value;

import net.bmahe.genetics4j.core.Individual;
import net.bmahe.genetics4j.core.spec.Optimization;

@Value.Immutable
public abstract class SelectiveRefinementTournament<T extends Comparable<T>> implements SelectionPolicy {

	public abstract Tournament<T> tournament();

	public abstract Comparator<Individual<T>> refinementComparator();

	public abstract float refinementRatio();

	@Value.Check
	public void check() {
		Validate.inclusiveBetween(0, 1, refinementRatio());
	}

	public static class Builder<T extends Comparable<T>> extends ImmutableSelectiveRefinementTournament.Builder<T> {
	}

}