package net.bmahe.genetics4j.core.evolutionlisteners;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.chromosomes.BitChromosome;
import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;

public class EvolutionListenerLogTopNTest {

	private Logger mockLogger;
	private AbstractEAConfiguration<Double> mockConfig;

	@BeforeEach
	public void setUp() {
		mockLogger = mock(Logger.class);
		mockConfig = mock(AbstractEAConfiguration.class);
		when(mockConfig.fitnessComparator()).thenReturn(Comparator.naturalOrder());
	}

	private Genotype createTestGenotype(String binaryString) {
		java.util.BitSet bitSet = new java.util.BitSet(binaryString.length());
		for (int i = 0; i < binaryString.length(); i++) {
			if (binaryString.charAt(i) == '1') {
				bitSet.set(i);
			}
		}
		BitChromosome chromosome = new BitChromosome(binaryString.length(), bitSet);
		return new Genotype(chromosome);
	}

	@Test
	public void testConstructorValidation() {
		// Test null logger
		assertThrows(NullPointerException.class, () -> new EvolutionListenerLogTopN<Double>(null, 5, 0));

		// Test invalid topN
		assertThrows(IllegalArgumentException.class, () -> new EvolutionListenerLogTopN<Double>(mockLogger, 0, 0));
		assertThrows(IllegalArgumentException.class, () -> new EvolutionListenerLogTopN<Double>(mockLogger, -1, 0));

		// Test invalid skipN
		assertThrows(IllegalArgumentException.class, () -> new EvolutionListenerLogTopN<Double>(mockLogger, 5, -1));

		// Test valid constructions
		assertDoesNotThrow(() -> new EvolutionListenerLogTopN<Double>(mockLogger, 1, 0));
		assertDoesNotThrow(() -> new EvolutionListenerLogTopN<Double>(mockLogger, 5, 10));
		assertDoesNotThrow(() -> new EvolutionListenerLogTopN<Double>(mockLogger, 3, 0, null, null));
	}

	@Test
	public void testPreEvaluationNullValidation() {
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 3, 0);
		assertThrows(NullPointerException.class, () -> listener.preEvaluation(null));
	}

	@Test
	public void testPreEvaluationSetsUpComparator() {
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 3, 0);

		// Should not throw
		assertDoesNotThrow(() -> listener.preEvaluation(mockConfig));

		// After preEvaluation, onEvolution should work
		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		assertDoesNotThrow(() -> listener.onEvolution(0, population, fitness, false));
	}

	@Test
	public void testOnEvolutionWithoutPreEvaluation() {
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 3, 0);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		// Should throw when preEvaluation was not called
		assertThrows(NullPointerException.class, () -> listener.onEvolution(0, population, fitness, false));
	}

	@Test
	public void testBasicTopNLogging() {
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 2, 0);
		listener.preEvaluation(mockConfig);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"),
				createTestGenotype("010"),
				createTestGenotype("111"),
				createTestGenotype("000"));
		List<Double> fitness = Arrays.asList(3.5, 1.2, 4.8, 0.5);

		listener.onEvolution(5, population, fitness, false);

		// Verify header message
		verify(mockLogger).info("Top {} individuals at generation {}", 2, 5L);

		// Verify individual logging - should log top 2 (4.8 and 3.5)
		ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
		ArgumentCaptor<Object> arg1Captor = ArgumentCaptor.forClass(Object.class);
		ArgumentCaptor<Object> arg2Captor = ArgumentCaptor.forClass(Object.class);

		verify(mockLogger, times(3)).info(messageCaptor.capture(), arg1Captor.capture(), arg2Captor.capture());

		List<Object> arg1Values = arg1Captor.getAllValues();
		List<Object> arg2Values = arg2Captor.getAllValues();

		// First call is the header, subsequent calls are individuals
		assert arg1Values.get(1)
				.equals(4.8); // Best fitness
		assert arg1Values.get(2)
				.equals(3.5); // Second best fitness
	}

	@Test
	public void testGenerationSkipping() {
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 2, 3);
		listener.preEvaluation(mockConfig);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		// Generation 0 should be logged (0 % 3 == 0)
		listener.onEvolution(0, population, fitness, false);
		verify(mockLogger, times(2)).info(anyString(), any(), any()); // Header + 1 individual

		// Reset mock
		mockLogger = mock(Logger.class);
		listener = new EvolutionListenerLogTopN<>(mockLogger, 2, 3);
		listener.preEvaluation(mockConfig);

		// Generation 1 should be skipped (1 % 3 != 0)
		listener.onEvolution(1, population, fitness, false);
		verify(mockLogger, never()).info(anyString(), any(), any());

		// Generation 2 should be skipped (2 % 3 != 0)
		listener.onEvolution(2, population, fitness, false);
		verify(mockLogger, never()).info(anyString(), any(), any());

		// Generation 3 should be logged (3 % 3 == 0)
		listener.onEvolution(3, population, fitness, false);
		verify(mockLogger, times(2)).info(anyString(), any(), any()); // Header + 1 individual
	}

	@Test
	public void testCustomComparator() {
		// Use reverse comparator for minimization
		Comparator<Double> minComparator = Double::compare;
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 2, 0, minComparator, null);
		listener.preEvaluation(mockConfig);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"), // fitness 3.5
				createTestGenotype("010"), // fitness 1.2
				createTestGenotype("111") // fitness 4.8
		);
		List<Double> fitness = Arrays.asList(3.5, 1.2, 4.8);

		listener.onEvolution(0, population, fitness, false);

		// Verify individual logging
		ArgumentCaptor<Object> arg1Captor = ArgumentCaptor.forClass(Object.class);
		verify(mockLogger, times(3)).info(anyString(), arg1Captor.capture(), any());

		List<Object> arg1Values = arg1Captor.getAllValues();
		// With minimization comparator, smallest values should be "best" But the comparator is reversed in the
		// implementation, so largest should still be first
		assert arg1Values.get(1)
				.equals(4.8); // Still highest first due to .reversed()
		assert arg1Values.get(2)
				.equals(3.5); // Second highest
	}

	@Test
	public void testCustomPrettyPrinter() {
		Function<Genotype, String> customPrinter = genotype -> "PRETTY_" + genotype.toString();
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 1, 0, null, customPrinter);
		listener.preEvaluation(mockConfig);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		listener.onEvolution(0, population, fitness, false);

		// Verify that custom printer was used
		ArgumentCaptor<Object> arg2Captor = ArgumentCaptor.forClass(Object.class);
		verify(mockLogger, times(2)).info(anyString(), any(), arg2Captor.capture());

		String formattedGenotype = (String) arg2Captor.getAllValues()
				.get(1);
		assert formattedGenotype.startsWith("PRETTY_");
	}

	@Test
	public void testDefaultPrettyPrinter() {
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 1, 0);
		listener.preEvaluation(mockConfig);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		listener.onEvolution(0, population, fitness, false);

		// Should use default toString() formatting
		ArgumentCaptor<Object> arg2Captor = ArgumentCaptor.forClass(Object.class);
		verify(mockLogger, times(2)).info(anyString(), any(), arg2Captor.capture());

		String formattedGenotype = (String) arg2Captor.getAllValues()
				.get(1);
		// Should be the default toString output
		assert formattedGenotype.contains("Genotype");
	}

	@Test
	public void testTopNLargerThanPopulation() {
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 10, 0); // topN = 10
		listener.preEvaluation(mockConfig);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"), createTestGenotype("010")); // population
																																			// size = 2
		List<Double> fitness = Arrays.asList(3.5, 1.2);

		listener.onEvolution(0, population, fitness, false);

		// Should log header + 2 individuals (all available)
		verify(mockLogger, times(3)).info(anyString(), any(), any());

		// Verify both individuals are logged
		ArgumentCaptor<Object> arg1Captor = ArgumentCaptor.forClass(Object.class);
		verify(mockLogger, times(3)).info(anyString(), arg1Captor.capture(), any());

		List<Object> arg1Values = arg1Captor.getAllValues();
		assert arg1Values.get(1)
				.equals(3.5); // Best fitness
		assert arg1Values.get(2)
				.equals(1.2); // Second fitness
	}

	@Test
	public void testEmptyPopulation() {
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 3, 0);
		listener.preEvaluation(mockConfig);

		List<Genotype> population = Collections.emptyList();
		List<Double> fitness = Collections.emptyList();

		listener.onEvolution(0, population, fitness, false);

		// Should only log the header, no individuals
		verify(mockLogger, times(1)).info("Top {} individuals at generation {}", 3, 0L);
	}

	@Test
	public void testSingleIndividual() {
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 5, 0);
		listener.preEvaluation(mockConfig);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		listener.onEvolution(0, population, fitness, false);

		// Should log header + 1 individual
		verify(mockLogger, times(2)).info(anyString(), any(), any());

		ArgumentCaptor<Object> arg1Captor = ArgumentCaptor.forClass(Object.class);
		verify(mockLogger, times(2)).info(anyString(), arg1Captor.capture(), any());

		List<Object> arg1Values = arg1Captor.getAllValues();
		assert arg1Values.get(1)
				.equals(3.5);
	}

	@Test
	public void testStringFitnessType() {
		EvolutionListenerLogTopN<String> listener = new EvolutionListenerLogTopN<>(mockLogger, 2, 0);

		@SuppressWarnings("unchecked")
		AbstractEAConfiguration<String> stringConfig = mock(AbstractEAConfiguration.class);
		when(stringConfig.fitnessComparator()).thenReturn(Comparator.naturalOrder());

		listener.preEvaluation(stringConfig);

		List<Genotype> population = Arrays
				.asList(createTestGenotype("101"), createTestGenotype("010"), createTestGenotype("111"));
		List<String> fitness = Arrays.asList("good", "bad", "excellent");

		listener.onEvolution(0, population, fitness, false);

		// Verify logging occurred
		verify(mockLogger, times(3)).info(anyString(), any(), any());

		ArgumentCaptor<Object> arg1Captor = ArgumentCaptor.forClass(Object.class);
		verify(mockLogger, times(3)).info(anyString(), arg1Captor.capture(), any());

		List<Object> arg1Values = arg1Captor.getAllValues();
		// Alphabetically: "good" > "excellent" > "bad" (reversed for "best first")
		assert arg1Values.get(1)
				.equals("good"); // Best alphabetically
		assert arg1Values.get(2)
				.equals("excellent"); // Second best
	}

	@Test
	public void testCustomFitnessType() {
		// Test with a custom comparable class
		class CustomFitness implements Comparable<CustomFitness> {
			private final int value;

			public CustomFitness(int value) {
				this.value = value;
			}

			@Override
			public int compareTo(CustomFitness other) {
				return Integer.compare(this.value, other.value);
			}

			@Override
			public String toString() {
				return "CF{" + value + "}";
			}
		}

		EvolutionListenerLogTopN<CustomFitness> listener = new EvolutionListenerLogTopN<>(mockLogger, 2, 0);

		@SuppressWarnings("unchecked")
		AbstractEAConfiguration<CustomFitness> customConfig = mock(AbstractEAConfiguration.class);
		when(customConfig.fitnessComparator()).thenReturn(Comparator.naturalOrder());

		listener.preEvaluation(customConfig);

		List<Genotype> population = Arrays
				.asList(createTestGenotype("101"), createTestGenotype("010"), createTestGenotype("111"));
		List<CustomFitness> fitness = Arrays.asList(new CustomFitness(10), new CustomFitness(5), new CustomFitness(15));

		listener.onEvolution(0, population, fitness, false);

		// Verify logging occurred
		verify(mockLogger, times(3)).info(anyString(), any(), any());

		ArgumentCaptor<Object> arg1Captor = ArgumentCaptor.forClass(Object.class);
		verify(mockLogger, times(3)).info(anyString(), arg1Captor.capture(), any());

		List<Object> arg1Values = arg1Captor.getAllValues();
		// Should be ordered by value: 15 > 10 (top 2)
		assert arg1Values.get(1)
				.toString()
				.equals("CF{15}");
		assert arg1Values.get(2)
				.toString()
				.equals("CF{10}");
	}

	@Test
	public void testConvenienceConstructor() {
		// Test the constructor that only takes logger, topN, and skipN
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 3, 2);
		listener.preEvaluation(mockConfig);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		// Should work without custom comparator or pretty printer
		assertDoesNotThrow(() -> listener.onEvolution(0, population, fitness, false));

		verify(mockLogger, times(2)).info(anyString(), any(), any());
	}

	@Test
	public void testZeroSkipLogsEveryGeneration() {
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 1, 0);
		listener.preEvaluation(mockConfig);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		// Test multiple consecutive generations
		for (long gen = 0; gen < 5; gen++) {
			listener.onEvolution(gen, population, fitness, false);
		}

		// Should log 5 times (header + individual for each generation)
		verify(mockLogger, times(10)).info(anyString(), any(), any());
	}

	@Test
	public void testLargeSkipValue() {
		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 1, 100);
		listener.preEvaluation(mockConfig);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		// Generation 0 should log (0 % 100 == 0)
		listener.onEvolution(0, population, fitness, false);
		verify(mockLogger, times(2)).info(anyString(), any(), any());

		// Reset mock
		mockLogger = mock(Logger.class);
		listener = new EvolutionListenerLogTopN<>(mockLogger, 1, 100);
		listener.preEvaluation(mockConfig);

		// Generations 1-99 should not log
		for (long gen = 1; gen < 100; gen++) {
			listener.onEvolution(gen, population, fitness, false);
		}
		verify(mockLogger, never()).info(anyString(), any(), any());

		// Generation 100 should log (100 % 100 == 0)
		listener.onEvolution(100, population, fitness, false);
		verify(mockLogger, times(2)).info(anyString(), any(), any());
	}

	@Test
	public void testUsesEAConfigurationComparatorWhenUserComparatorIsNull() {
		// Create a custom comparator for the EA configuration
		Comparator<Double> configComparator = Comparator.reverseOrder();
		when(mockConfig.fitnessComparator()).thenReturn(configComparator);

		EvolutionListenerLogTopN<Double> listener = new EvolutionListenerLogTopN<>(mockLogger, 2, 0, null, null); // null
																																						// user
																																						// comparator
		listener.preEvaluation(mockConfig);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"), createTestGenotype("010"));
		List<Double> fitness = Arrays.asList(3.5, 1.2);

		listener.onEvolution(0, population, fitness, false);

		// The EA config comparator is reverse order, but it gets reversed again in the listener So we should still see
		// higher values first
		ArgumentCaptor<Object> arg1Captor = ArgumentCaptor.forClass(Object.class);
		verify(mockLogger, times(3)).info(anyString(), arg1Captor.capture(), any());

		List<Object> arg1Values = arg1Captor.getAllValues();
		assert arg1Values.get(1)
				.equals(1.2); // Should be lowest first due to double reversal
		assert arg1Values.get(2)
				.equals(3.5);
	}
}