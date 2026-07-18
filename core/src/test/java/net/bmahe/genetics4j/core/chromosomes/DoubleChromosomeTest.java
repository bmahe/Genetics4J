package net.bmahe.genetics4j.core.chromosomes;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;


import org.junit.jupiter.api.Test;

class DoubleChromosomeTest {

	private static final double EPSILON = 0.0001D;

	@Test
	void noValues() {
		assertThrows(NullPointerException.class, () -> new DoubleChromosome(10, 0.0, 10.0, null));
	}

	@Test
	void zeroSize() {
		assertThrows(IllegalArgumentException.class, () -> new DoubleChromosome(0, 0, 10, new double[2]));
	}

	@Test
	void negativeSize() {
		assertThrows(IllegalArgumentException.class, () -> new DoubleChromosome(-10, 0, 10, new double[2]));
	}

	@Test
	void minGreaterThanMax() {
		assertThrows(IllegalArgumentException.class, () -> new DoubleChromosome(10, 100, 10, new double[10]));
	}

	@Test
	void sizeAndValueLengthDontMatch() {
		assertThrows(IllegalArgumentException.class, () -> new DoubleChromosome(10, 100, 1000, new double[11]));
	}

	@Test
	void simple() {

		final double[] values = { 10.0, 2, 4, 3, 500, 21 };
		final double minValue = 1.0;
		final double maxValue = 1000.0;

		final DoubleChromosome doubleChromosome1 = new DoubleChromosome(values.length, minValue, maxValue, values);
		final DoubleChromosome doubleChromosome2 = new DoubleChromosome(values.length, minValue, maxValue, values);

		assertEquals(doubleChromosome1, doubleChromosome2);
		assertNotSame(doubleChromosome1, doubleChromosome2);
		assertNotSame(doubleChromosome1.getValues(), doubleChromosome2.getValues());
		assertArrayEquals(values, doubleChromosome1.getValues(), EPSILON);
		assertArrayEquals(values, doubleChromosome2.getValues(), EPSILON);
		assertEquals(values.length, doubleChromosome1.getNumAlleles());
		assertEquals(values.length, doubleChromosome1.getSize());
		assertEquals(minValue, doubleChromosome1.getMinValue(), EPSILON);
		assertEquals(maxValue, doubleChromosome1.getMaxValue(), EPSILON);

		for (int i = 0; i < values.length; i++) {
			final double value = values[i];
			assertEquals(value, doubleChromosome1.getAllele(i), EPSILON);
			assertEquals(value, doubleChromosome1.getValues()[i], EPSILON);
		}
	}
}