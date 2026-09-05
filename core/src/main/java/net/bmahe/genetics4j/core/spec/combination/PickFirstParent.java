package net.bmahe.genetics4j.core.spec.combination;

import org.immutables.value.Value;

@Value.Immutable
public abstract class PickFirstParent implements CombinationPolicy {

	public static PickFirstParent build() {
		return ImmutablePickFirstParent.builder().build();
	}
}