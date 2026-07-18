package net.bmahe.genetics4j.core.selection;

import java.util.List;
import java.util.Objects;


import org.apache.commons.lang3.Validate;

import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.Population;
import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;
import net.bmahe.genetics4j.core.spec.AbstractEAExecutionContext;
import net.bmahe.genetics4j.core.spec.selection.SelectAll;
import net.bmahe.genetics4j.core.spec.selection.SelectionPolicy;

public class SelectAllPolicyHandler<T extends Comparable<T>> implements SelectionPolicyHandler<T> {

	public SelectAllPolicyHandler() {
	}

	@Override
	public boolean canHandle(final SelectionPolicy selectionPolicy) {
		Objects.requireNonNull(selectionPolicy);
		return selectionPolicy instanceof SelectAll;
	}

	@Override
	public Selector<T> resolve(AbstractEAExecutionContext<T> eaExecutionContext,
			AbstractEAConfiguration<T> eaConfiguration, SelectionPolicyHandlerResolver<T> selectionPolicyHandlerResolver,
			SelectionPolicy selectionPolicy) {
		Objects.requireNonNull(selectionPolicy);
		Validate.isInstanceOf(SelectAll.class, selectionPolicy);

		return new Selector<>() {

			@Override
			public Population<T> select(final AbstractEAConfiguration<T> eaConfiguration, final long generation,
					final int numIndividuals, final List<Genotype> population, final List<T> fitnessScore) {
				Objects.requireNonNull(eaConfiguration);
				Objects.requireNonNull(population);
				Objects.requireNonNull(fitnessScore);
				Validate.isTrue(numIndividuals > 0);
				Validate.isTrue(population.isEmpty() == false, "population cannot be empty");
				Validate.isTrue(fitnessScore.isEmpty() == false, "fitnessScore cannot be empty");
				Validate.isTrue(fitnessScore.size() == population.size());

				final Population<T> selected = new Population<>();

				int i = 0;
				while (selected.size() < numIndividuals) {
					selected.add(population.get(i), fitnessScore.get(i));

					i = (i + 1) % population.size();
				}

				return selected;
			}
		};
	}
}