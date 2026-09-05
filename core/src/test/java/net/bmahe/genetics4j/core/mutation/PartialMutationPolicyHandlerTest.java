package net.bmahe.genetics4j.core.mutation;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.spec.EAExecutionContext;
import net.bmahe.genetics4j.core.spec.EAExecutionContexts;
import net.bmahe.genetics4j.core.spec.mutation.ImmutableRandomMutation;
import net.bmahe.genetics4j.core.spec.mutation.PartialMutation;
import net.bmahe.genetics4j.core.spec.mutation.RandomMutation;
import net.bmahe.genetics4j.core.spec.mutation.SwapMutation;

class PartialMutationPolicyHandlerTest {

	@Test
	void canHandleRequiresMutationPolicy() {
		final PartialMutationPolicyHandler<Double> handler = new PartialMutationPolicyHandler<>();

		assertThrows(NullPointerException.class, () -> handler.canHandle(null, null));
	}

	@Test
	void canHandleRequiresResolver() {
		final PartialMutationPolicyHandler<Double> handler = new PartialMutationPolicyHandler<>();

		assertThrows(
				NullPointerException.class,
				() -> handler.canHandle(null, PartialMutation.of(0, RandomMutation.of(0.1))));
	}

	@Test
	void canHandle() {
		final EAExecutionContext<Double> eaExecutionContext = EAExecutionContexts.<Double>forScalarFitness()
				.populationSize(100)
				.build();
		final MutationPolicyHandlerResolver<Double> resolver = new MutationPolicyHandlerResolver<>(eaExecutionContext);
		final PartialMutationPolicyHandler<Double> handler = new PartialMutationPolicyHandler<>();

		assertTrue(handler.canHandle(resolver, PartialMutation.of(0, RandomMutation.of(0.1))));
		assertFalse(handler.canHandle(resolver, ImmutableRandomMutation.of(0.1)));
		assertFalse(handler.canHandle(resolver, SwapMutation.ofFixedNumSwap(0.1, 2)));
	}
}
