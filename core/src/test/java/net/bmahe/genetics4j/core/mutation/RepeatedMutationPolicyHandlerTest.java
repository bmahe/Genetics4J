package net.bmahe.genetics4j.core.mutation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.random.RandomGenerator;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;
import net.bmahe.genetics4j.core.spec.AbstractEAExecutionContext;
import net.bmahe.genetics4j.core.spec.mutation.MutationPolicy;
import net.bmahe.genetics4j.core.spec.mutation.RandomMutation;
import net.bmahe.genetics4j.core.spec.mutation.RepeatedMutation;

class RepeatedMutationPolicyHandlerTest {

	@Test
	void randomGeneratorIsRequired() {
		assertThrows(NullPointerException.class, () -> new RepeatedMutationPolicyHandler<Double>(null));
	}

	@Test
	@SuppressWarnings("unchecked")
	void canHandle() {
		final RandomGenerator randomGenerator = mock(RandomGenerator.class);
		final MutationPolicyHandlerResolver<Double> resolver = mock(MutationPolicyHandlerResolver.class);
		final MutationPolicy childMutationPolicy = RandomMutation.of(0.1);
		final MutationPolicy repeatedMutation = RepeatedMutation.ofExactly(2, childMutationPolicy);
		final var handler = new RepeatedMutationPolicyHandler<Double>(randomGenerator);

		when(resolver.canHandle(childMutationPolicy)).thenReturn(true);

		assertTrue(handler.canHandle(resolver, repeatedMutation));
		assertFalse(handler.canHandle(resolver, childMutationPolicy));
		assertThrows(NullPointerException.class, () -> handler.canHandle(null, repeatedMutation));
		assertThrows(NullPointerException.class, () -> handler.canHandle(resolver, null));
	}

	@Test
	@SuppressWarnings("unchecked")
	void createsRepeatedMutator() {
		final RandomGenerator randomGenerator = mock(RandomGenerator.class);
		final MutationPolicyHandlerResolver<Double> resolver = mock(MutationPolicyHandlerResolver.class);
		final MutationPolicyHandler<Double> childHandler = mock(MutationPolicyHandler.class);
		final Mutator childMutator = mock(Mutator.class);
		final AbstractEAExecutionContext<Double> executionContext = mock(AbstractEAExecutionContext.class);
		final AbstractEAConfiguration<Double> configuration = mock(AbstractEAConfiguration.class);
		final MutationPolicy childMutationPolicy = RandomMutation.of(0.1);
		final RepeatedMutation repeatedMutation = RepeatedMutation.of(2, 4, childMutationPolicy);
		final var handler = new RepeatedMutationPolicyHandler<Double>(randomGenerator);

		when(resolver.resolve(childMutationPolicy)).thenReturn(childHandler);
		when(childHandler.createMutator(executionContext, configuration, resolver, childMutationPolicy))
				.thenReturn(childMutator);

		final Mutator mutator = handler.createMutator(executionContext, configuration, resolver, repeatedMutation);

		assertInstanceOf(RepeatedMutator.class, mutator);
		verify(resolver).resolve(childMutationPolicy);
		verify(childHandler).createMutator(executionContext, configuration, resolver, childMutationPolicy);
	}
}
