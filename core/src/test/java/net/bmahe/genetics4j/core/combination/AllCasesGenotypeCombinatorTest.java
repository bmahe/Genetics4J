package net.bmahe.genetics4j.core.combination;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.chromosomes.IntChromosome;
import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;
import net.bmahe.genetics4j.core.spec.chromosome.ChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableBitChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableIntChromosomeSpec;

class AllCasesGenotypeCombinatorTest {

	private AbstractEAConfiguration<Double> createConfigWithSpecs(final ChromosomeSpec... specs) {
		final AbstractEAConfiguration<Double> mockConfig = mock(AbstractEAConfiguration.class);
		when(mockConfig.chromosomeSpecs()).thenReturn(List.of(specs));
		return mockConfig;
	}

	@Test
	void combineRequiresEAConfiguration() {
		final AllCasesGenotypeCombinator combinator = new AllCasesGenotypeCombinator();

		assertThrows(NullPointerException.class, () -> combinator.combine(null, List.of(List.of())));
	}

	@Test
	void combineRequiresChromosomes() {
		final AbstractEAConfiguration<Double> config = createConfigWithSpecs(ImmutableBitChromosomeSpec.of(3));
		final AllCasesGenotypeCombinator combinator = new AllCasesGenotypeCombinator();

		assertThrows(NullPointerException.class, () -> combinator.combine(config, null));
	}

	@Test
	void combineRequiresMatchingSpecCount() {
		final AbstractEAConfiguration<Double> config = createConfigWithSpecs(
				ImmutableBitChromosomeSpec.of(3),
				ImmutableIntChromosomeSpec.of(4, 0, 10));
		final AllCasesGenotypeCombinator combinator = new AllCasesGenotypeCombinator();

		assertThrows(IllegalArgumentException.class, () -> combinator.combine(config, List.of(List.of())));
	}

	@Test
	void combineEmptyListReturnsEmpty() {
		final AbstractEAConfiguration<Double> config = createConfigWithSpecs(ImmutableIntChromosomeSpec.of(4, 0, 10));
		final AllCasesGenotypeCombinator combinator = new AllCasesGenotypeCombinator();

		final List<Genotype> result = combinator.combine(config, List.of(Collections.emptyList()));
		assertTrue(result.isEmpty());
	}

	@Test
	void combineSingleChromosomePosition() {
		final AbstractEAConfiguration<Double> config = createConfigWithSpecs(ImmutableIntChromosomeSpec.of(4, 0, 10));
		final AllCasesGenotypeCombinator combinator = new AllCasesGenotypeCombinator();

		final IntChromosome chromo1 = new IntChromosome(4, 0, 10, new int[] { 0, 1, 2, 3 });
		final IntChromosome chromo2 = new IntChromosome(4, 0, 10, new int[] { 3, 2, 1, 0 });

		final List<Genotype> result = combinator.combine(config, List.of(List.of(chromo1, chromo2)));

		assertEquals(2, result.size());
		assertEquals(chromo1, result.get(0).getChromosome(0));
		assertEquals(chromo2, result.get(1).getChromosome(0));
	}

	@Test
	void combineCartesianProduct() {
		final AbstractEAConfiguration<Double> config = createConfigWithSpecs(
				ImmutableIntChromosomeSpec.of(4, 0, 10),
				ImmutableBitChromosomeSpec.of(3));
		final AllCasesGenotypeCombinator combinator = new AllCasesGenotypeCombinator();

		final IntChromosome intChromo1 = new IntChromosome(4, 0, 10, new int[] { 0, 1, 2, 3 });
		final IntChromosome intChromo2 = new IntChromosome(4, 0, 10, new int[] { 3, 2, 1, 0 });

		final IntChromosome bitAsInt1 = new IntChromosome(3, 0, 1, new int[] { 0, 1, 0 });
		final IntChromosome bitAsInt2 = new IntChromosome(3, 0, 1, new int[] { 1, 0, 1 });

		final List<Genotype> result = combinator
				.combine(config, List.of(List.of(intChromo1, intChromo2), List.of(bitAsInt1, bitAsInt2)));

		assertEquals(4, result.size());

		assertEquals(intChromo1, result.get(0).getChromosome(0));
		assertEquals(bitAsInt1, result.get(0).getChromosome(1));

		assertEquals(intChromo2, result.get(1).getChromosome(0));
		assertEquals(bitAsInt1, result.get(1).getChromosome(1));

		assertEquals(intChromo1, result.get(2).getChromosome(0));
		assertEquals(bitAsInt2, result.get(2).getChromosome(1));

		assertEquals(intChromo2, result.get(3).getChromosome(0));
		assertEquals(bitAsInt2, result.get(3).getChromosome(1));
	}

	@Test
	void combineThreeByThree() {
		final AbstractEAConfiguration<Double> config = createConfigWithSpecs(
				ImmutableIntChromosomeSpec.of(4, 0, 10),
				ImmutableIntChromosomeSpec.of(4, 0, 10));
		final AllCasesGenotypeCombinator combinator = new AllCasesGenotypeCombinator();

		final IntChromosome a1 = new IntChromosome(4, 0, 10, new int[] { 0, 0, 0, 0 });
		final IntChromosome a2 = new IntChromosome(4, 0, 10, new int[] { 1, 1, 1, 1 });
		final IntChromosome a3 = new IntChromosome(4, 0, 10, new int[] { 2, 2, 2, 2 });

		final IntChromosome b1 = new IntChromosome(4, 0, 10, new int[] { 3, 3, 3, 3 });
		final IntChromosome b2 = new IntChromosome(4, 0, 10, new int[] { 4, 4, 4, 4 });
		final IntChromosome b3 = new IntChromosome(4, 0, 10, new int[] { 5, 5, 5, 5 });

		final List<Genotype> result = combinator.combine(config, List.of(List.of(a1, a2, a3), List.of(b1, b2, b3)));

		assertEquals(9, result.size());
		final List<IntChromosome> firstList = List.of(a1, a2, a3);
		final List<IntChromosome> secondList = List.of(b1, b2, b3);
		for (int i = 0; i < 9; i++) {
			final int firstIndex = i % 3;
			final int secondIndex = i / 3;
			assertEquals(firstList.get(firstIndex), result.get(i).getChromosome(0));
			assertEquals(secondList.get(secondIndex), result.get(i).getChromosome(1));
		}
	}
}
