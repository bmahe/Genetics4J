package net.bmahe.genetics4j.core.spec.mutation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RepeatedMutationTest {

	private final MutationPolicy childMutationPolicy = RandomMutation.of(0.1);

	@Test
	void fixedRepetitions() {
		final RepeatedMutation repeatedMutation = RepeatedMutation.ofExactly(3, childMutationPolicy);

		assertEquals(3, repeatedMutation.minRepetitions());
		assertEquals(3, repeatedMutation.maxRepetitions());
		assertSame(childMutationPolicy, repeatedMutation.mutationPolicy());
	}

	@Test
	void repetitionsUpToMaximum() {
		final RepeatedMutation repeatedMutation = RepeatedMutation.ofUpTo(5, childMutationPolicy);

		assertEquals(1, repeatedMutation.minRepetitions());
		assertEquals(5, repeatedMutation.maxRepetitions());
		assertSame(childMutationPolicy, repeatedMutation.mutationPolicy());
	}

	@Test
	void variableRepetitions() {
		final RepeatedMutation repeatedMutation = RepeatedMutation.of(2, 5, childMutationPolicy);

		assertEquals(2, repeatedMutation.minRepetitions());
		assertEquals(5, repeatedMutation.maxRepetitions());
		assertSame(childMutationPolicy, repeatedMutation.mutationPolicy());
	}

	@Test
	void builder() {
		final RepeatedMutation repeatedMutation = RepeatedMutation.builder()
				.minRepetitions(4)
				.maxRepetitions(7)
				.mutationPolicy(childMutationPolicy)
				.build();

		assertEquals(4, repeatedMutation.minRepetitions());
		assertEquals(7, repeatedMutation.maxRepetitions());
		assertSame(childMutationPolicy, repeatedMutation.mutationPolicy());
	}

	@Test
	void validation() {
		assertThrows(IllegalArgumentException.class, () -> RepeatedMutation.ofExactly(0, childMutationPolicy));
		assertThrows(IllegalArgumentException.class, () -> RepeatedMutation.ofExactly(-1, childMutationPolicy));
		assertThrows(IllegalArgumentException.class, () -> RepeatedMutation.ofUpTo(0, childMutationPolicy));
		assertThrows(IllegalArgumentException.class, () -> RepeatedMutation.ofUpTo(-1, childMutationPolicy));
		assertThrows(IllegalArgumentException.class, () -> RepeatedMutation.of(3, 2, childMutationPolicy));
		assertThrows(NullPointerException.class, () -> RepeatedMutation.ofExactly(1, null));
	}
}
