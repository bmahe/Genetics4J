package net.bmahe.genetics4j.core.mutation;

import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;

import org.apache.commons.lang3.Validate;

import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;
import net.bmahe.genetics4j.core.spec.AbstractEAExecutionContext;
import net.bmahe.genetics4j.core.spec.mutation.MultiMutations;
import net.bmahe.genetics4j.core.spec.mutation.MutationPolicy;

public class MultiMutationsPolicyHandler<T extends Comparable<T>> implements MutationPolicyHandler<T> {

	private final RandomGenerator randomGenerator;

	public MultiMutationsPolicyHandler(final RandomGenerator _randomGenerator) {
		Objects.requireNonNull(_randomGenerator);

		this.randomGenerator = _randomGenerator;
	}

	@Override
	public boolean canHandle(final MutationPolicyHandlerResolver<T> mutationPolicyHandlerResolver,
			final MutationPolicy mutationPolicy) {
		Objects.requireNonNull(mutationPolicyHandlerResolver);
		Objects.requireNonNull(mutationPolicy);

		if (mutationPolicy instanceof MultiMutations == false) {
			return false;
		}

		final MultiMutations multiMutations = (MultiMutations) mutationPolicy;

		return multiMutations.mutationPolicies()
				.stream()
				.allMatch((mp) -> mutationPolicyHandlerResolver.canHandle(mp));
	}

	@Override
	public Mutator createMutator(final AbstractEAExecutionContext<T> eaExecutionContext,
			final AbstractEAConfiguration<T> eaConfiguration,
			final MutationPolicyHandlerResolver<T> mutationPolicyHandlerResolver, final MutationPolicy mutationPolicy) {
		Objects.requireNonNull(eaExecutionContext);
		Objects.requireNonNull(eaConfiguration);
		Objects.requireNonNull(mutationPolicyHandlerResolver);
		Objects.requireNonNull(mutationPolicy);
		Validate.isInstanceOf(MultiMutations.class, mutationPolicy);

		final MultiMutations multiMutations = (MultiMutations) mutationPolicy;

		final List<Mutator> mutators = multiMutations.mutationPolicies()
				.stream()
				.map((mp) -> {

					final MutationPolicyHandler<T> mutationPolicyHandler = mutationPolicyHandlerResolver.resolve(mp);

					return mutationPolicyHandler
							.createMutator(eaExecutionContext, eaConfiguration, mutationPolicyHandlerResolver, mp);
				})
				.collect(Collectors.toList());

		return new Mutator() {

			@Override
			public Genotype mutate(final long generation, final Genotype original) {
				Validate.isTrue(generation >= 0);
				Objects.requireNonNull(original);

				final int selectedMutatorIndex = randomGenerator.nextInt(mutators.size());

				return mutators.get(selectedMutatorIndex)
						.mutate(generation, original);
			}
		};
	}
}