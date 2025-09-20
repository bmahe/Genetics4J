package net.bmahe.genetics4j.core.evolutionlisteners;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.function.Function;

import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.Genotype;

public class EvolutionListenersTest {

	@Test
	public void testOfDefaultBasic() {
		EvolutionListener<Double> listener = EvolutionListeners.ofDefault();
		assertNotNull(listener);
		assertTrue(listener instanceof DefaultEvolutionListener);
	}

	@Test
	public void testOfDefaultWithSkipN() {
		EvolutionListener<Double> listener = EvolutionListeners.ofDefault(5);
		assertNotNull(listener);
		assertTrue(listener instanceof DefaultEvolutionListener);
	}

	@Test
	public void testOfDefaultWithTopNAndSkipN() {
		EvolutionListener<Double> listener = EvolutionListeners.ofDefault(3, 5);
		assertNotNull(listener);
		assertTrue(listener instanceof DefaultEvolutionListener);
	}

	@Test
	public void testOfDefaultWithPrettyPrinter() {
		Function<Genotype, String> prettyPrinter = genotype -> "Test: " + genotype.toString();
		EvolutionListener<Double> listener = EvolutionListeners.ofDefault(2, prettyPrinter);
		assertNotNull(listener);
		assertTrue(listener instanceof DefaultEvolutionListener);
	}

	@Test
	public void testOfDefaultWithAllParameters() {
		Function<Genotype, String> prettyPrinter = genotype -> "Custom: " + genotype.toString();
		EvolutionListener<Double> listener = EvolutionListeners.ofDefault(3, 5, prettyPrinter);
		assertNotNull(listener);
		assertTrue(listener instanceof DefaultEvolutionListener);
	}

	@Test
	public void testOfDefaultWithStringFitness() {
		EvolutionListener<String> listener = EvolutionListeners.ofDefault();
		assertNotNull(listener);
		assertTrue(listener instanceof DefaultEvolutionListener);
	}

	@Test
	public void testOfDefaultWithCustomComparableFitness() {
		class CustomFitness implements Comparable<CustomFitness> {
			private final int value;

			public CustomFitness(int value) {
				this.value = value;
			}

			@Override
			public int compareTo(CustomFitness other) {
				return Integer.compare(this.value, other.value);
			}
		}

		EvolutionListener<CustomFitness> listener = EvolutionListeners.ofDefault();
		assertNotNull(listener);
		assertTrue(listener instanceof DefaultEvolutionListener);
	}
}