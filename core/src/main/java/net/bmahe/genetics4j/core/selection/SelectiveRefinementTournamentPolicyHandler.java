package net.bmahe.genetics4j.core.selection;

import java.util.Objects;
import java.util.random.RandomGenerator;


import org.apache.commons.lang3.Validate;

import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;
import net.bmahe.genetics4j.core.spec.AbstractEAExecutionContext;
import net.bmahe.genetics4j.core.spec.selection.SelectionPolicy;
import net.bmahe.genetics4j.core.spec.selection.SelectiveRefinementTournament;

public class SelectiveRefinementTournamentPolicyHandler<T extends Comparable<T>> implements SelectionPolicyHandler<T> {
	private final RandomGenerator randomGenerator;

	public SelectiveRefinementTournamentPolicyHandler(final RandomGenerator _randomGenerator) {
		Objects.requireNonNull(_randomGenerator);

		this.randomGenerator = _randomGenerator;
	}

	@Override
	public boolean canHandle(final SelectionPolicy selectionPolicy) {
		Objects.requireNonNull(selectionPolicy);

		return selectionPolicy instanceof SelectiveRefinementTournament;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Selector<T> resolve(final AbstractEAExecutionContext<T> eaExecutionContext,
			final AbstractEAConfiguration<T> eaConfiguration,
			final SelectionPolicyHandlerResolver<T> selectionPolicyHandlerResolver,
			final SelectionPolicy selectionPolicy) {
		Objects.requireNonNull(selectionPolicy);
		Validate.isInstanceOf(SelectiveRefinementTournament.class, selectionPolicy);

		return new SelectiveRefinementTournamentSelector<>((SelectiveRefinementTournament<T>) selectionPolicy,
				randomGenerator);
	}
}