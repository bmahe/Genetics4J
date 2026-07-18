package net.bmahe.genetics4j.core.spec.mutation;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;


import org.immutables.value.Value;

/**
 * Select uniformly a mutation policy among a list
 *
 */
@Value.Immutable
public abstract class MultiMutations implements MutationPolicy {

	@Value.Parameter
	public abstract List<MutationPolicy> mutationPolicies();

	@Value.Check
	protected void check() {
		Objects.requireNonNull(mutationPolicies());
	}

	public static MultiMutations of(final List<MutationPolicy> mutationPolicies) {
		return ImmutableMultiMutations.of(mutationPolicies);
	}

	public static MultiMutations of(final MutationPolicy... mutationPolicies) {
		return ImmutableMultiMutations.of(Arrays.asList(mutationPolicies));
	}
}