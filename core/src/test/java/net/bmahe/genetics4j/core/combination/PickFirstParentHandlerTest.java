package net.bmahe.genetics4j.core.combination;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.chromosomes.Chromosome;
import net.bmahe.genetics4j.core.chromosomes.IntChromosome;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableIntChromosomeSpec;
import net.bmahe.genetics4j.core.spec.combination.PickFirstParent;
import net.bmahe.genetics4j.core.spec.combination.SinglePointCrossover;

class PickFirstParentHandlerTest {

	@Test
	void canHandleRequiresCombinationPolicy() {
		final PickFirstParentHandler<Double> handler = new PickFirstParentHandler<>();

		assertThrows(
				NullPointerException.class,
				() -> handler.canHandle(null, null, ImmutableIntChromosomeSpec.of(10, 0, 100)));
	}

	@Test
	void canHandle() {
		final PickFirstParentHandler<Double> handler = new PickFirstParentHandler<>();

		assertTrue(handler.canHandle(null, PickFirstParent.build(), ImmutableIntChromosomeSpec.of(10, 0, 100)));
		assertFalse(handler.canHandle(null, SinglePointCrossover.build(), ImmutableIntChromosomeSpec.of(10, 0, 100)));
	}

	@Test
	void combineReturnsFirstParent() {
		final PickFirstParentHandler<Double> handler = new PickFirstParentHandler<>();

		final ChromosomeCombinator<Double> combinator = handler
				.resolve(null, PickFirstParent.build(), ImmutableIntChromosomeSpec.of(10, 0, 100));

		assertNotNull(combinator);

		final IntChromosome chromosome1 = new IntChromosome(4, 0, 10, new int[] { 0, 1, 2, 3 });
		final IntChromosome chromosome2 = new IntChromosome(4, 0, 10, new int[] { 3, 2, 1, 0 });
		final List<Chromosome> result = combinator.combine(null, chromosome1, 1.0, chromosome2, 2.0);

		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals(chromosome1, result.getFirst());
	}

	@Test
	void combineRequiresFirstChromosome() {
		final PickFirstParentHandler<Double> handler = new PickFirstParentHandler<>();

		final ChromosomeCombinator<Double> combinator = handler
				.resolve(null, PickFirstParent.build(), ImmutableIntChromosomeSpec.of(10, 0, 100));

		final IntChromosome chromosome2 = new IntChromosome(4, 0, 10, new int[] { 3, 2, 1, 0 });
		assertThrows(NullPointerException.class, () -> combinator.combine(null, null, 1.0, chromosome2, 2.0));
	}
}
