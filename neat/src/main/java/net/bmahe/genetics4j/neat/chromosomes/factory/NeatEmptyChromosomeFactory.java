package net.bmahe.genetics4j.neat.chromosomes.factory;

import java.util.List;
import java.util.Objects;


import org.apache.commons.lang3.Validate;

import net.bmahe.genetics4j.core.chromosomes.factory.ChromosomeFactory;
import net.bmahe.genetics4j.core.spec.chromosome.ChromosomeSpec;
import net.bmahe.genetics4j.neat.chromosomes.NeatChromosome;
import net.bmahe.genetics4j.neat.spec.NeatChromosomeSpec;

public class NeatEmptyChromosomeFactory implements ChromosomeFactory<NeatChromosome> {

	@Override
	public boolean canHandle(final ChromosomeSpec chromosomeSpec) {
		Objects.requireNonNull(chromosomeSpec);

		return chromosomeSpec instanceof NeatChromosomeSpec;
	}

	@Override
	public NeatChromosome generate(ChromosomeSpec chromosomeSpec) {
		Objects.requireNonNull(chromosomeSpec);
		Validate.isInstanceOf(NeatChromosomeSpec.class, chromosomeSpec);

		final NeatChromosomeSpec neatChromosomeSpec = (NeatChromosomeSpec) chromosomeSpec;
		final var nodeLayout = neatChromosomeSpec.nodeLayout();
		float minWeightValue = neatChromosomeSpec.minWeightValue();
		float maxWeightValue = neatChromosomeSpec.maxWeightValue();

		return new NeatChromosome(nodeLayout, minWeightValue, maxWeightValue, List.of());
	}
}
