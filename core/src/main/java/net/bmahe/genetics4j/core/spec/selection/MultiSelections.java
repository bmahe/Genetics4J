package net.bmahe.genetics4j.core.spec.selection;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;


import org.immutables.value.Value;

@Value.Immutable
public abstract class MultiSelections implements SelectionPolicy {

	@Value.Parameter
	public abstract List<SelectionPolicy> selectionPolicies();

	@Value.Check
	protected void check() {
		Objects.requireNonNull(selectionPolicies());
	}

	public static MultiSelections of(final List<SelectionPolicy> selectionPolicies) {
		return ImmutableMultiSelections.of(selectionPolicies);
	}

	public static MultiSelections of(final SelectionPolicy... selectionPolicies) {
		return ImmutableMultiSelections.of(Arrays.asList(selectionPolicies));
	}
}