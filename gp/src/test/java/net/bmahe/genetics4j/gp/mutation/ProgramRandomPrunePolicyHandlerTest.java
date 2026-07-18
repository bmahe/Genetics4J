package net.bmahe.genetics4j.gp.mutation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.Random;


import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.mutation.MutationPolicyHandlerResolver;
import net.bmahe.genetics4j.core.mutation.Mutator;
import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;
import net.bmahe.genetics4j.core.spec.EAExecutionContext;
import net.bmahe.genetics4j.core.spec.mutation.SwapMutation;
import net.bmahe.genetics4j.gp.program.ProgramHelper;
import net.bmahe.genetics4j.gp.spec.mutation.ProgramRandomPrune;

class ProgramRandomPrunePolicyHandlerTest {

	@Test
	void noCtorArguments() {
		assertThrows(NullPointerException.class, () -> new ProgramRandomPrunePolicyHandler(null, null));
	}

	@Test
	void noRandomCtorArguments() {
		final Random random = new Random();
		final ProgramHelper programHelper = new ProgramHelper(random);

		assertThrows(NullPointerException.class, () -> new ProgramRandomPrunePolicyHandler(null, programHelper));
	}

	@Test
	void noProgramGeneratorCtorArguments() {
		assertThrows(NullPointerException.class, () -> new ProgramRandomPrunePolicyHandler(new Random(), null));
	}

	@Test
	void canHandleNoMutationPolicyHandlerResolver() {
		final Random random = new Random();
		final ProgramHelper programHelper = new ProgramHelper(random);

		final ProgramRandomPrune mutationPolicy = ProgramRandomPrune.of(0.12);

		final ProgramRandomPrunePolicyHandler programRandomPrunePolicyHandler = new ProgramRandomPrunePolicyHandler(
				random,
				programHelper);

		assertThrows(NullPointerException.class, () -> programRandomPrunePolicyHandler.canHandle(null, mutationPolicy));
	}

	@Test
	void canHandleNoMutationPolicy() {
		final Random random = new Random();
		final ProgramHelper programHelper = new ProgramHelper(random);

		final ProgramRandomPrunePolicyHandler programRandomPrunePolicyHandler = new ProgramRandomPrunePolicyHandler(
				random,
				programHelper);

		final MutationPolicyHandlerResolver mockMutationPolicyHandlerResolver = mock(MutationPolicyHandlerResolver.class);
		assertThrows(
				NullPointerException.class,
					() -> programRandomPrunePolicyHandler.canHandle(mockMutationPolicyHandlerResolver, null));
	}

	@Test
	void canHandle() {
		final Random random = new Random();
		final ProgramHelper programHelper = new ProgramHelper(random);

		final ProgramRandomPrune mutationPolicy = ProgramRandomPrune.of(0.12);
		final ProgramRandomPrunePolicyHandler programRandomPrunePolicyHandler = new ProgramRandomPrunePolicyHandler(
				random,
				programHelper);

		final MutationPolicyHandlerResolver mockMutationPolicyHandlerResolver = mock(MutationPolicyHandlerResolver.class);

		assertTrue(programRandomPrunePolicyHandler.canHandle(mockMutationPolicyHandlerResolver, mutationPolicy));
		assertFalse(
				programRandomPrunePolicyHandler
						.canHandle(mockMutationPolicyHandlerResolver, SwapMutation.of(0.2, 10, true)));
	}

	@Test
	void createMutator() {
		final Random random = new Random();
		final ProgramHelper programHelper = new ProgramHelper(random);

		final ProgramRandomPrune mutationPolicy = ProgramRandomPrune.of(0.12);
		final ProgramRandomPrunePolicyHandler programRandomPrunePolicyHandler = new ProgramRandomPrunePolicyHandler(
				random,
				programHelper);

		final MutationPolicyHandlerResolver mockMutationPolicyHandlerResolver = mock(MutationPolicyHandlerResolver.class);
		final EAExecutionContext mockEaExecutionContext = mock(EAExecutionContext.class);
		final AbstractEAConfiguration mockEaConfiguration = mock(AbstractEAConfiguration.class);

		final Mutator mutator = programRandomPrunePolicyHandler.createMutator(
				mockEaExecutionContext,
					mockEaConfiguration,
					mockMutationPolicyHandlerResolver,
					mutationPolicy);
		assertNotNull(mutator);
		assertInstanceOf(ProgramRandomPruneMutator.class, mutator);
	}
}