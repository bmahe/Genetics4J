package net.bmahe.genetics4j.core.chromosomes.factory;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Random;


import org.junit.jupiter.api.Test;

import net.bmahe.genetics4j.core.chromosomes.Chromosome;
import net.bmahe.genetics4j.core.chromosomes.factory.ImmutableChromosomeFactoryProvider.Builder;
import net.bmahe.genetics4j.core.spec.chromosome.ChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableBitChromosomeSpec;
import net.bmahe.genetics4j.core.spec.chromosome.ImmutableIntChromosomeSpec;

class ChromosomeFactoryProviderTest {

	@Test
	void nullChromosomeSpec() {

		final Random random = new Random();

		final Builder builder = ChromosomeFactoryProvider.builder();
		builder.randomGenerator(random);
		final ChromosomeFactoryProvider chromosomeFactoryProvider = builder.build();

		assertThrows(NullPointerException.class, () -> chromosomeFactoryProvider.provideChromosomeFactory(null));
	}

	@Test
	void unknownChromosomeSpec() {

		final Random random = new Random();

		final Builder builder = ChromosomeFactoryProvider.builder();
		builder.randomGenerator(random);
		final ChromosomeFactoryProvider chromosomeFactoryProvider = builder.build();

		assertThrows(
				IllegalStateException.class,
					() -> chromosomeFactoryProvider.provideChromosomeFactory(new ChromosomeSpec() {
					}));
	}

	@Test
	void bitChromosomeSpec() {

		final Random random = new Random();

		final Builder builder = ChromosomeFactoryProvider.builder();
		builder.randomGenerator(random);
		final ChromosomeFactoryProvider chromosomeFactoryProvider = builder.build();

		final ChromosomeFactory<? extends Chromosome> chromosomeFactory = chromosomeFactoryProvider
				.provideChromosomeFactory(ImmutableBitChromosomeSpec.of(10));

		assertInstanceOf(BitChromosomeFactory.class, chromosomeFactory);
	}

	@Test
	void intChromosomeSpec() {

		final Random random = new Random();

		final Builder builder = ChromosomeFactoryProvider.builder();
		builder.randomGenerator(random);
		final ChromosomeFactoryProvider chromosomeFactoryProvider = builder.build();

		final ChromosomeFactory<? extends Chromosome> chromosomeFactory = chromosomeFactoryProvider
				.provideChromosomeFactory(ImmutableIntChromosomeSpec.of(10, 10, 10));

		assertInstanceOf(IntChromosomeFactory.class, chromosomeFactory);
	}

	@Test
	void simple() {

		final Random random = new Random();

		final Builder builder = ChromosomeFactoryProvider.builder();
		builder.randomGenerator(random);
		final ChromosomeFactoryProvider chromosomeFactoryProvider = builder.build();

		assertSame(random, chromosomeFactoryProvider.randomGenerator());
		assertNotNull(chromosomeFactoryProvider.chromosomeFactories());
	}
}