package net.bmahe.genetics4j.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.BitSet;
import java.util.function.Function;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.chromosomes.BitChromosome;
import net.bmahe.genetics4j.core.chromosomes.Chromosome;
import net.bmahe.genetics4j.core.chromosomes.IntChromosome;

public class FitnessTest {

	@Test
	public void forChromosome_validSingleChromosome() {
		// Create a genotype with a single BitChromosome
		final BitSet bitSet = new BitSet(5);
		bitSet.set(0);
		bitSet.set(2);
		bitSet.set(4);
		final BitChromosome bitChromosome = new BitChromosome(5, bitSet);
		final Genotype genotype = new Genotype(bitChromosome);

		// Create fitness function that counts set bits
		final Function<BitChromosome, Integer> countSetBits = chromosome -> chromosome.countOnes();
		final Fitness<Integer> fitness = Fitness.forChromosome(0, countSetBits);

		// Test
		final Integer result = fitness.compute(genotype);
		assertEquals(3, result);
	}

	@Test
	public void forChromosome_validMultipleChromosomes() {
		// Create a genotype with multiple chromosomes
		final BitSet bitSet = new BitSet(3);
		bitSet.set(1);
		final BitChromosome bitChromosome = new BitChromosome(3, bitSet);
		final IntChromosome intChromosome = new IntChromosome(3, 0, 50, new int[] { 10, 20, 30 });
		final Genotype genotype = new Genotype(bitChromosome, intChromosome);

		// Create fitness function for the second chromosome (IntChromosome)
		final Function<IntChromosome, Integer> sumValues = chromosome -> {
			int sum = 0;
			for (int i = 0; i < chromosome.getSize(); i++) {
				sum += chromosome.getAllele(i);
			}
			return sum;
		};
		final Fitness<Integer> fitness = Fitness.forChromosome(1, sumValues);

		// Test
		final Integer result = fitness.compute(genotype);
		assertEquals(60, result);
	}

	@Test
	public void forChromosome_negativeIndex() {
		final Function<Chromosome, Integer> dummyFunction = chromosome -> 1;

		assertThrows(IllegalArgumentException.class, () -> Fitness.forChromosome(-1, dummyFunction));
	}

	@Test
	public void forChromosome_nullFunction() {
		assertThrows(NullPointerException.class, () -> Fitness.forChromosome(0, null));
	}

	@Test
	public void forChromosome_indexOutOfBounds() {
		// Create genotype with single chromosome
		final BitChromosome bitChromosome = new BitChromosome(3, new BitSet());
		final Genotype genotype = new Genotype(bitChromosome);

		// Create fitness function for index 1 (which doesn't exist)
		final Function<BitChromosome, Integer> dummyFunction = chromosome -> 1;
		final Fitness<Integer> fitness = Fitness.forChromosome(1, dummyFunction);

		// Test that runtime exception occurs when accessing non-existent chromosome
		assertThrows(IllegalArgumentException.class, () -> fitness.compute(genotype));
	}

	@Test
	public void forChromosome_classCastException() {
		// Create genotype with BitChromosome
		final BitChromosome bitChromosome = new BitChromosome(3, new BitSet());
		final Genotype genotype = new Genotype(bitChromosome);

		// Create fitness function expecting IntChromosome but will get BitChromosome
		final Function<IntChromosome, Integer> intFunction = chromosome -> chromosome.getSize();
		final Fitness<Integer> fitness = Fitness.forChromosome(0, intFunction);

		// Test that ClassCastException occurs when types don't match
		assertThrows(ClassCastException.class, () -> fitness.compute(genotype));
	}

	@Test
	public void forChromosome_zeroIndexValid() {
		// Test that index 0 works correctly
		final IntChromosome intChromosome = new IntChromosome(1, 0, 100, new int[] { 42 });
		final Genotype genotype = new Genotype(intChromosome);

		final Function<IntChromosome, Integer> getFirstAllele = chromosome -> chromosome.getAllele(0);
		final Fitness<Integer> fitness = Fitness.forChromosome(0, getFirstAllele);

		final Integer result = fitness.compute(genotype);
		assertEquals(42, result);
	}

}