package net.bmahe.genetics4j.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.chromosomes.IntChromosome;

public class PopulationIteratorTest {

	private List<Genotype> testGenotypes;
	private List<Integer> testFitnesses;
	private Population<Integer> testPopulation;

	@BeforeEach
	public void setUp() {
		testGenotypes = new ArrayList<>();
		testFitnesses = new ArrayList<>();
		for (int i = 0; i < 5; i++) {
			final Genotype genotype = new Genotype(new IntChromosome(1, 0, 100, new int[] { i }));
			testGenotypes.add(genotype);
			testFitnesses.add(i * 10);
		}
		testPopulation = new Population<>(testGenotypes, testFitnesses);
	}

	@Test
	public void constructorWithNullPopulation() {
		assertThrows(NullPointerException.class, () -> new PopulationIterator<Integer>(null));
	}

	@Test
	public void constructorWithValidPopulation() {
		final PopulationIterator<Integer> iterator = new PopulationIterator<>(testPopulation);
		assertNotNull(iterator);
	}

	@Test
	public void hasNextOnEmptyPopulation() {
		final Population<Integer> emptyPopulation = new Population<Integer>(Collections.emptyList(),
				Collections.emptyList());
		final PopulationIterator<Integer> iterator = new PopulationIterator<>(emptyPopulation);

		assertFalse(iterator.hasNext());
	}

	@Test
	public void hasNextOnNonEmptyPopulation() {
		final PopulationIterator<Integer> iterator = new PopulationIterator<>(testPopulation);

		assertTrue(iterator.hasNext());
	}

	@Test
	public void hasNextMultipleCalls() {
		final PopulationIterator<Integer> iterator = new PopulationIterator<>(testPopulation);

		// Multiple calls to hasNext should not advance the iterator
		assertTrue(iterator.hasNext());
		assertTrue(iterator.hasNext());
		assertTrue(iterator.hasNext());

		// First call to next should still return first element
		final Individual<Integer> first = iterator.next();
		assertEquals(testGenotypes.get(0), first.genotype());
		assertEquals(testFitnesses.get(0), first.fitness());
	}

	@Test
	public void nextOnEmptyPopulation() {
		final Population<Integer> emptyPopulation = new Population<Integer>(Collections.emptyList(),
				Collections.emptyList());
		final PopulationIterator<Integer> iterator = new PopulationIterator<>(emptyPopulation);

		// Current implementation throws IllegalArgumentException through Population.getGenotype()
		assertThrows(IllegalArgumentException.class, iterator::next);
	}

	@Test
	public void nextReturnsCorrectIndividual() {
		final PopulationIterator<Integer> iterator = new PopulationIterator<>(testPopulation);

		final Individual<Integer> individual = iterator.next();

		assertNotNull(individual);
		assertEquals(testGenotypes.get(0), individual.genotype());
		assertEquals(testFitnesses.get(0), individual.fitness());
	}

	@Test
	public void nextAdvancesIterator() {
		final PopulationIterator<Integer> iterator = new PopulationIterator<>(testPopulation);

		// Get first individual
		final Individual<Integer> first = iterator.next();
		assertEquals(testGenotypes.get(0), first.genotype());
		assertEquals(testFitnesses.get(0), first.fitness());

		// Get second individual
		final Individual<Integer> second = iterator.next();
		assertEquals(testGenotypes.get(1), second.genotype());
		assertEquals(testFitnesses.get(1), second.fitness());
	}

	@Test
	public void completeIteration() {
		final PopulationIterator<Integer> iterator = new PopulationIterator<>(testPopulation);

		for (int i = 0; i < testPopulation.size(); i++) {
			assertTrue(iterator.hasNext());
			final Individual<Integer> individual = iterator.next();
			assertEquals(testGenotypes.get(i), individual.genotype());
			assertEquals(testFitnesses.get(i), individual.fitness());
		}

		assertFalse(iterator.hasNext());
	}

	@Test
	public void nextAfterIterationComplete() {
		final PopulationIterator<Integer> iterator = new PopulationIterator<>(testPopulation);

		// Exhaust the iterator
		while (iterator.hasNext()) {
			iterator.next();
		}

		// Calling next again should throw exception
		assertThrows(IllegalArgumentException.class, iterator::next);
	}

	@Test
	public void iteratorIntegrationWithEnhancedForLoop() {
		final List<Individual<Integer>> iteratedIndividuals = new ArrayList<>();

		for (Individual<Integer> individual : testPopulation) {
			iteratedIndividuals.add(individual);
		}

		assertEquals(testPopulation.size(), iteratedIndividuals.size());
		for (int i = 0; i < testPopulation.size(); i++) {
			assertEquals(testGenotypes.get(i),
					iteratedIndividuals.get(i)
							.genotype());
			assertEquals(testFitnesses.get(i),
					iteratedIndividuals.get(i)
							.fitness());
		}
	}

	@Test
	public void iteratorIntegrationWithWhileLoop() {
		final PopulationIterator<Integer> iterator = new PopulationIterator<>(testPopulation);
		final List<Individual<Integer>> iteratedIndividuals = new ArrayList<>();

		while (iterator.hasNext()) {
			iteratedIndividuals.add(iterator.next());
		}

		assertEquals(testPopulation.size(), iteratedIndividuals.size());
		for (int i = 0; i < testPopulation.size(); i++) {
			assertEquals(testGenotypes.get(i),
					iteratedIndividuals.get(i)
							.genotype());
			assertEquals(testFitnesses.get(i),
					iteratedIndividuals.get(i)
							.fitness());
		}
	}

	@Test
	public void multipleIteratorsOnSamePopulation() {
		final PopulationIterator<Integer> iterator1 = new PopulationIterator<>(testPopulation);
		final PopulationIterator<Integer> iterator2 = new PopulationIterator<>(testPopulation);

		// Both iterators should be independent
		assertTrue(iterator1.hasNext());
		assertTrue(iterator2.hasNext());

		final Individual<Integer> first1 = iterator1.next();
		final Individual<Integer> first2 = iterator2.next();

		// Should return the same individual data
		assertEquals(first1.genotype(), first2.genotype());
		assertEquals(first1.fitness(), first2.fitness());

		// But iterators should be independent
		assertTrue(iterator1.hasNext());
		assertTrue(iterator2.hasNext());
	}

	@Test
	public void singleElementPopulation() {
		final Genotype singleGenotype = new Genotype(new IntChromosome(1, 0, 100, new int[] { 42 }));
		final Population<Integer> singlePopulation = new Population<>(List.of(singleGenotype), List.of(100));
		final PopulationIterator<Integer> iterator = new PopulationIterator<>(singlePopulation);

		assertTrue(iterator.hasNext());
		final Individual<Integer> individual = iterator.next();
		assertEquals(singleGenotype, individual.genotype());
		assertEquals(Integer.valueOf(100), individual.fitness());

		assertFalse(iterator.hasNext());
		assertThrows(IllegalArgumentException.class, iterator::next);
	}

	@Test
	public void iteratorWithDifferentGeneticTypes() {
		// Test with Double fitness type
		final List<Genotype> doubleGenotypes = new ArrayList<>();
		final List<Double> doubleFitnesses = new ArrayList<>();
		for (int i = 0; i < 3; i++) {
			final Genotype genotype = new Genotype(new IntChromosome(1, 0, 100, new int[] { i }));
			doubleGenotypes.add(genotype);
			doubleFitnesses.add(i * 1.5);
		}

		final Population<Double> doublePopulation = new Population<>(doubleGenotypes, doubleFitnesses);
		final PopulationIterator<Double> iterator = new PopulationIterator<>(doublePopulation);

		int count = 0;
		while (iterator.hasNext()) {
			final Individual<Double> individual = iterator.next();
			assertEquals(doubleGenotypes.get(count), individual.genotype());
			assertEquals(doubleFitnesses.get(count), individual.fitness());
			count++;
		}

		assertEquals(3, count);
	}

	@Test
	public void iteratorStateConsistency() {
		final PopulationIterator<Integer> iterator = new PopulationIterator<>(testPopulation);

		// Verify initial state
		assertTrue(iterator.hasNext());

		// Iterate through half
		for (int i = 0; i < testPopulation.size() / 2; i++) {
			iterator.next();
		}

		// Should still have elements
		assertTrue(iterator.hasNext());

		// Complete iteration
		while (iterator.hasNext()) {
			iterator.next();
		}

		// Should be exhausted
		assertFalse(iterator.hasNext());
	}

	@Test
	public void iteratorWithJavaIteratorInterface() {
		final Iterator<Individual<Integer>> iterator = testPopulation.iterator();

		assertNotNull(iterator);
		assertTrue(iterator instanceof PopulationIterator);

		final List<Individual<Integer>> collected = new ArrayList<>();
		iterator.forEachRemaining(collected::add);

		assertEquals(testPopulation.size(), collected.size());
		for (int i = 0; i < testPopulation.size(); i++) {
			assertEquals(testGenotypes.get(i),
					collected.get(i)
							.genotype());
			assertEquals(testFitnesses.get(i),
					collected.get(i)
							.fitness());
		}
	}
}