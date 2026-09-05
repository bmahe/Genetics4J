package net.bmahe.genetics4j.core.mutation;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Random;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.spec.mutation.ImmutableRandomMutation;
import net.bmahe.genetics4j.core.spec.mutation.SwapMutation;

class SwapMutationPolicyHandlerTest {

	@Test
	void randomIsRequired() {
		assertThrows(NullPointerException.class, () -> new SwapMutationPolicyHandler<Double>(null));
	}

	@Test
	void canHandleRequiresMutationPolicy() {
		final SwapMutationPolicyHandler<Double> handler = new SwapMutationPolicyHandler<>(new Random());

		assertThrows(NullPointerException.class, () -> handler.canHandle(null, null));
	}

	@Test
	void canHandle() {
		final SwapMutationPolicyHandler<Double> handler = new SwapMutationPolicyHandler<>(new Random());

		assertTrue(handler.canHandle(null, SwapMutation.ofFixedNumSwap(0.1, 2)));
		assertFalse(handler.canHandle(null, ImmutableRandomMutation.of(0.1)));
	}
}
