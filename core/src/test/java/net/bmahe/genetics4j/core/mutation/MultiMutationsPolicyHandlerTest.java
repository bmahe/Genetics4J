package net.bmahe.genetics4j.core.mutation;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Random;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.spec.EAExecutionContext;
import net.bmahe.genetics4j.core.spec.EAExecutionContexts;
import net.bmahe.genetics4j.core.spec.mutation.ImmutableRandomMutation;
import net.bmahe.genetics4j.core.spec.mutation.MultiMutations;
import net.bmahe.genetics4j.core.spec.mutation.RandomMutation;
import net.bmahe.genetics4j.core.spec.mutation.SwapMutation;

class MultiMutationsPolicyHandlerTest {

	@Test
	void randomIsRequired() {
		assertThrows(NullPointerException.class, () -> new MultiMutationsPolicyHandler<Double>(null));
	}

	@Test
	void canHandleRequiresMutationPolicy() {
		final MultiMutationsPolicyHandler<Double> handler = new MultiMutationsPolicyHandler<>(new Random());

		assertThrows(NullPointerException.class, () -> handler.canHandle(null, null));
	}

	@Test
	void canHandleRequiresResolver() {
		final MultiMutationsPolicyHandler<Double> handler = new MultiMutationsPolicyHandler<>(new Random());

		assertThrows(
				NullPointerException.class,
				() -> handler.canHandle(null, MultiMutations.of(RandomMutation.of(0.1))));
	}

	@Test
	void canHandle() {
		final EAExecutionContext<Double> eaExecutionContext = EAExecutionContexts.<Double>forScalarFitness()
				.populationSize(100)
				.build();
		final MutationPolicyHandlerResolver<Double> resolver = new MutationPolicyHandlerResolver<>(eaExecutionContext);
		final MultiMutationsPolicyHandler<Double> handler = new MultiMutationsPolicyHandler<>(new Random());

		assertTrue(
				handler
						.canHandle(resolver, MultiMutations.of(RandomMutation.of(0.1), SwapMutation.ofFixedNumSwap(0.1, 2))));
		assertFalse(handler.canHandle(resolver, ImmutableRandomMutation.of(0.1)));
		assertFalse(handler.canHandle(resolver, SwapMutation.ofFixedNumSwap(0.1, 2)));
	}
}
