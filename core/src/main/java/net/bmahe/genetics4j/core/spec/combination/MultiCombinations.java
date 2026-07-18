package net.bmahe.genetics4j.core.spec.combination;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;


import org.immutables.value.Value;

@Value.Immutable
public abstract class MultiCombinations implements CombinationPolicy {

	@Value.Parameter
	public abstract List<CombinationPolicy> combinationPolicies();

	@Value.Check
	protected void check() {
		Objects.requireNonNull(combinationPolicies());
	}

	public static MultiCombinations of(final List<CombinationPolicy> combinationPolicies) {
		return ImmutableMultiCombinations.of(combinationPolicies);
	}

	public static MultiCombinations of(final CombinationPolicy... combinationPolicies) {
		return ImmutableMultiCombinations.of(Arrays.asList(combinationPolicies));
	}
}