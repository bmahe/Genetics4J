package net.bmahe.genetics4j.core.evolutionlisteners;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.Genotype;
import net.bmahe.genetics4j.core.chromosomes.BitChromosome;
import net.bmahe.genetics4j.core.chromosomes.Chromosome;
import net.bmahe.genetics4j.core.spec.AbstractEAConfiguration;

public class DefaultEvolutionListenerTest {

	private PrintStream originalOut;
	private ByteArrayOutputStream capturedOutput;

	@BeforeEach
	public void setUp() {
		originalOut = System.out;
		capturedOutput = new ByteArrayOutputStream();
		System.setOut(new PrintStream(capturedOutput));
	}

	@AfterEach
	public void tearDown() {
		System.setOut(originalOut);
	}

	private String getCapturedOutput() {
		return capturedOutput.toString();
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

	@SuppressWarnings("unchecked")
	private <T extends Comparable<T>> void setupMockConfig(DefaultEvolutionListener<T> listener) {
		AbstractEAConfiguration<T> mockConfig = mock(AbstractEAConfiguration.class);
		when(mockConfig.fitnessComparator()).thenReturn((Comparator<T>) Comparator.naturalOrder());
		listener.preEvaluation(mockConfig);
	}

	@Test
	public void testConstructorValidation() {
		assertThrows(IllegalArgumentException.class, () -> new DefaultEvolutionListener<Double>(-1));
		assertThrows(IllegalArgumentException.class, () -> new DefaultEvolutionListener<Double>(0));
		assertThrows(IllegalArgumentException.class, () -> new DefaultEvolutionListener<Double>(1, -1));

		assertDoesNotThrow(() -> new DefaultEvolutionListener<Double>());
		assertDoesNotThrow(() -> new DefaultEvolutionListener<Double>(1));
		assertDoesNotThrow(() -> new DefaultEvolutionListener<Double>(5, 0));
		assertDoesNotThrow(() -> new DefaultEvolutionListener<Double>(1, 10));
	}

	@Test
	public void testBasicFunctionality() {
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>();
		setupMockConfig(listener);

		List<Genotype> population = Arrays.asList(
				createTestGenotype("101"),
				createTestGenotype("010"),
				createTestGenotype("111")
		);
		List<Double> fitness = Arrays.asList(3.5, 1.2, 4.8);

		listener.onEvolution(0, population, fitness, false);

		String output = getCapturedOutput();
		assert output.contains("Generation 0");
		assert output.contains("Population size: 3");
		assert output.contains("Best individual:");
		assert output.contains("Fitness: 4.8");
	}

	@Test
	public void testTopNFunctionality() {
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>(2);
		setupMockConfig(listener);

		List<Genotype> population = Arrays.asList(
				createTestGenotype("101"),
				createTestGenotype("010"),
				createTestGenotype("111"),
				createTestGenotype("000")
		);
		List<Double> fitness = Arrays.asList(3.5, 1.2, 4.8, 0.5);

		listener.onEvolution(5, population, fitness, false);

		String output = getCapturedOutput();
		assert output.contains("Generation 5");
		assert output.contains("Population size: 4");
		assert output.contains("Top 2 individuals:");
		assert output.contains("Fitness: 4.8");
		assert output.contains("Fitness: 3.5");
		assert !output.contains("Fitness: 1.2");
		assert !output.contains("Fitness: 0.5");
	}

	@Test
	public void testGenerationSkipping() {
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>(1, 2);
		setupMockConfig(listener);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		// Generation 0 should be displayed (0 % 3 == 0)
		listener.onEvolution(0, population, fitness, false);
		String output1 = getCapturedOutput();
		assert output1.contains("Generation 0");

		// Reset captured output
		capturedOutput.reset();

		// Generation 1 should be skipped (1 % 3 != 0)
		listener.onEvolution(1, population, fitness, false);
		String output2 = getCapturedOutput();
		assert output2.isEmpty();

		// Generation 2 should be skipped (2 % 3 != 0)
		listener.onEvolution(2, population, fitness, false);
		String output3 = getCapturedOutput();
		assert output3.isEmpty();

		// Generation 3 should be displayed (3 % 3 == 0)
		listener.onEvolution(3, population, fitness, false);
		String output4 = getCapturedOutput();
		assert output4.contains("Generation 3");
	}

	@Test
	public void testCustomPrettyPrinter() {
		Function<Genotype, String> prettyPrinter = genotype -> "Custom: " + genotype.toString();
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>(1, prettyPrinter);
		setupMockConfig(listener);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		listener.onEvolution(0, population, fitness, false);

		String output = getCapturedOutput();
		assert output.contains("Custom: ");
	}

	@Test
	public void testCustomComparator() {
		// Reverse comparator for minimum fitness instead of maximum
		Comparator<Double> reverseComparator = Comparator.reverseOrder();
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>(1, 0, reverseComparator, null);
		setupMockConfig(listener);

		List<Genotype> population = Arrays.asList(
				createTestGenotype("101"),
				createTestGenotype("010"),
				createTestGenotype("111")
		);
		List<Double> fitness = Arrays.asList(3.5, 1.2, 4.8);

		listener.onEvolution(0, population, fitness, false);

		String output = getCapturedOutput();
		// Should show the minimum fitness (1.2) as "best" with reverse comparator
		assert output.contains("Fitness: 1.2");
	}

	@Test
	public void testPreEvaluationNullValidation() {
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>();
		assertThrows(NullPointerException.class, () -> listener.preEvaluation(null));
	}

	@Test
	public void testOnEvolutionWithoutPreEvaluation() {
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>();

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		// Should throw when preEvaluation was not called
		assertThrows(NullPointerException.class,
				() -> listener.onEvolution(0, population, fitness, false));
	}

	@Test
	public void testThreadNameInOutput() {
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>();
		setupMockConfig(listener);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		listener.onEvolution(0, population, fitness, false);

		String output = getCapturedOutput();
		String currentThreadName = Thread.currentThread().getName();
		assert output.contains("[" + currentThreadName + "]");
	}

	@Test
	public void testTimestampInOutput() {
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>();
		setupMockConfig(listener);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		listener.onEvolution(0, population, fitness, false);

		String output = getCapturedOutput();
		// Should contain a timestamp in ISO format (year-month-day pattern)
		assert output.contains("-") && output.contains("T") && output.contains(":");
	}

	@Test
	public void testStringFitnessType() {
		DefaultEvolutionListener<String> listener = new DefaultEvolutionListener<>();
		setupMockConfig(listener);

		List<Genotype> population = Arrays.asList(
				createTestGenotype("101"),
				createTestGenotype("010")
		);
		List<String> fitness = Arrays.asList("good", "excellent");

		listener.onEvolution(0, population, fitness, false);

		String output = getCapturedOutput();
		assert output.contains("Generation 0");
		// "good" > "excellent" alphabetically, so "good" should be the best
		assert output.contains("Fitness: good");
	}

	@Test
	public void testEmptyPopulation() {
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>();
		setupMockConfig(listener);

		List<Genotype> population = Collections.emptyList();
		List<Double> fitness = Collections.emptyList();

		listener.onEvolution(0, population, fitness, false);

		String output = getCapturedOutput();
		assert output.contains("Generation 0");
		assert output.contains("Population size: 0");
		assert output.contains("No individuals to display");
	}

	@Test
	public void testCompletionStatus() {
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>();
		setupMockConfig(listener);

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		// Test not completed
		listener.onEvolution(0, population, fitness, false);
		String output1 = getCapturedOutput();
		assert output1.contains("Generation 0");
		assert !output1.contains("(COMPLETED)");
		assert !output1.contains("Evolution completed successfully!");

		// Reset captured output
		capturedOutput.reset();

		// Test completed
		listener.onEvolution(10, population, fitness, true);
		String output2 = getCapturedOutput();
		assert output2.contains("Generation 10");
		assert output2.contains("(COMPLETED)");
		assert output2.contains("Evolution completed successfully!");
	}

	@Test
	public void testNullParameterValidation() {
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>();

		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		assertThrows(NullPointerException.class,
				() -> listener.onEvolution(0, null, fitness, false));
		assertThrows(NullPointerException.class,
				() -> listener.onEvolution(0, population, null, false));
	}

	@Test
	public void testTopNLargerThanPopulation() {
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>(10); // topN = 10
		setupMockConfig(listener);

		List<Genotype> population = Arrays.asList(
				createTestGenotype("101"),
				createTestGenotype("010")
		); // population size = 2
		List<Double> fitness = Arrays.asList(3.5, 1.2);

		listener.onEvolution(0, population, fitness, false);

		String output = getCapturedOutput();
		assert output.contains("Top 2 individuals:"); // Should cap at population size
		assert output.contains("Fitness: 3.5");
		assert output.contains("Fitness: 1.2");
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
				return "CustomFitness{" + value + "}";
			}
		}

		DefaultEvolutionListener<CustomFitness> listener = new DefaultEvolutionListener<>();
		setupMockConfig(listener);

		List<Genotype> population = Arrays.asList(
				createTestGenotype("101"),
				createTestGenotype("010")
		);
		List<CustomFitness> fitness = Arrays.asList(
				new CustomFitness(10),
				new CustomFitness(5)
		);

		listener.onEvolution(0, population, fitness, false);

		String output = getCapturedOutput();
		assert output.contains("Generation 0");
		assert output.contains("CustomFitness{10}"); // Higher value should be best
	}

	@Test
	@SuppressWarnings("unchecked")
	public void testPreEvaluationConfiguresComparator() {
		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>();

		// Mock EA configuration
		AbstractEAConfiguration<Double> mockConfig = mock(AbstractEAConfiguration.class);
		Comparator<Double> mockComparator = Comparator.naturalOrder();
		when(mockConfig.fitnessComparator()).thenReturn(mockComparator);

		// Call preEvaluation
		assertDoesNotThrow(() -> listener.preEvaluation(mockConfig));

		// Test that the listener works after preEvaluation
		List<Genotype> population = Arrays.asList(createTestGenotype("101"));
		List<Double> fitness = Arrays.asList(3.5);

		assertDoesNotThrow(() -> listener.onEvolution(0, population, fitness, false));

		String output = getCapturedOutput();
		assert output.contains("Generation 0");
		assert output.contains("Fitness: 3.5");
	}

	@Test
	public void testWithAllConstructorParameters() {
		Comparator<Double> customComparator = Double::compareTo;
		Function<Genotype, String> customPrinter = genotype -> "CUSTOM_" + genotype.toString();

		DefaultEvolutionListener<Double> listener = new DefaultEvolutionListener<>(2, 1, customComparator, customPrinter);
		setupMockConfig(listener);

		List<Genotype> population = Arrays.asList(
				createTestGenotype("101"),
				createTestGenotype("010")
		);
		List<Double> fitness = Arrays.asList(3.5, 1.2);

		listener.onEvolution(0, population, fitness, false);

		String output = getCapturedOutput();
		assert output.contains("Generation 0");
		assert output.contains("Top 2 individuals:");
		assert output.contains("CUSTOM_");
	}
}