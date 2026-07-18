package net.bmahe.genetics4j.core.evolutionlisteners;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.function.Function;


import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.Genotype;

class EvolutionListenersTest {

	@Test
	void ofDefaultBasic() {
		EvolutionListener<Double> listener = EvolutionListeners.ofDefault();
		assertNotNull(listener);
		assertInstanceOf(DefaultEvolutionListener.class, listener);
	}

	@Test
	void ofDefaultWithSkipN() {
		EvolutionListener<Double> listener = EvolutionListeners.ofDefault(5);
		assertNotNull(listener);
		assertInstanceOf(DefaultEvolutionListener.class, listener);
	}

	@Test
	void ofDefaultWithTopNAndSkipN() {
		EvolutionListener<Double> listener = EvolutionListeners.ofDefault(3, 5);
		assertNotNull(listener);
		assertInstanceOf(DefaultEvolutionListener.class, listener);
	}

	@Test
	void ofDefaultWithPrettyPrinter() {
		Function<Genotype, String> prettyPrinter = genotype -> "Test: " + genotype.toString();
		EvolutionListener<Double> listener = EvolutionListeners.ofDefault(2, prettyPrinter);
		assertNotNull(listener);
		assertInstanceOf(DefaultEvolutionListener.class, listener);
	}

	@Test
	void ofDefaultWithAllParameters() {
		Function<Genotype, String> prettyPrinter = genotype -> "Custom: " + genotype.toString();
		EvolutionListener<Double> listener = EvolutionListeners.ofDefault(3, 5, prettyPrinter);
		assertNotNull(listener);
		assertInstanceOf(DefaultEvolutionListener.class, listener);
	}

	@Test
	void ofDefaultWithStringFitness() {
		EvolutionListener<String> listener = EvolutionListeners.ofDefault();
		assertNotNull(listener);
		assertInstanceOf(DefaultEvolutionListener.class, listener);
	}

	@Test
	void ofDefaultWithCustomComparableFitness() {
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
		assertInstanceOf(DefaultEvolutionListener.class, listener);
	}
}