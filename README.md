<div align="center">

# 🧬 Genetics4j

A practical and modern Java library for evolutionary computation

[![pipeline status](https://gitlab.com/bmahe/genetics4j/badges/master/pipeline.svg)](https://gitlab.com/bmahe/genetics4j/-/commits/master)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-25+-orange.svg)](https://openjdk.java.net/)
[![Maven Central](https://img.shields.io/maven-central/v/net.bmahe.genetics4j/core)]()

[Quick Start](https://genetics4j.org/docs/quickstart.html) • [Documentation](https://genetics4j.org) • [Examples](https://genetics4j.org/samples/) • [API Docs](https://genetics4j.org/apidocs/index.html)

</div>

---

## Overview

Genetics4j is a cutting-edge, high-performance Java library for evolutionary algorithms. It covers standard genetic algorithms, strongly typed genetic programming, multi-objective methods (NSGA-II, SPEA-II), NEAT neural networks, and GPU-backed workloads through OpenCL. Modules are independent, so you can pull in only the components required for a project.

## Quick Start

### Java compatibility

| Genetics4j | Minimum Java version |
|---|---|
| 6.x | Java 25 |
| 5.x | Java 21 |

Projects that must remain on Java 21 should use Genetics4j 5.x.

```xml
<dependency>
    <groupId>net.bmahe.genetics4j</groupId>
    <artifactId>core</artifactId>
    <version>5.3</version>
</dependency>
```

```java
import net.bmahe.genetics4j.core.chromosomes.*;
import net.bmahe.genetics4j.core.evolutionlisteners.*;
import net.bmahe.genetics4j.core.spec.selection.*;
import net.bmahe.genetics4j.core.spec.mutation.*;
import net.bmahe.genetics4j.core.spec.chromosome.*;
import net.bmahe.genetics4j.core.spec.combination.*;
import net.bmahe.genetics4j.core.spec.*;
import net.bmahe.genetics4j.core.termination.*;
import net.bmahe.genetics4j.core.*;

var chromosomeSpec = IntChromosomeSpec.of(20, 0, 20);
Fitness<Integer> fitnessEvaluator = (genotype) -> {
	final var intChromosome = genotype.getChromosome(0, IntChromosome.class);
	return intChromosome.sum();
};

// Describe the problem
var config = new EAConfiguration.Builder<Integer>()
    .chromosomeSpecs(chromosomeSpec)
    .parentSelectionPolicy(Tournament.of(3))
    .combinationPolicy(MultiPointCrossover.of(2))
    .mutationPolicies(SwapMutation.ofFixedNumSwap(0.1, 2))
    .fitness(fitnessEvaluator)
        .termination(Terminations.ofStableFitness(10))
    .build();

// Describe how we will support the execution
var executionContext = EAExecutionContexts.<Integer>standard()
                                .populationSize(100)
                                .addEvolutionListeners(EvolutionListeners.ofDefault())
                                .build();

var eaSystem = EASystemFactory.from(config, executionContext);
var result = eaSystem.evolve();
var bestSolution = result.bestGenotype();
```

## Feature Highlights

- Genetic algorithms with Bit, Int, Double, Float, and Tree chromosomes plus configurable selection, crossover, and mutation strategies
- Strongly typed genetic programming with custom function sets and safe evaluation
- Multi-objective optimization via NSGA-II and SPEA-II utilities for managing Pareto fronts
- NEAT: feed-forward and recurrent executors, innovation tracking, speciation, and NEAT-specific operators
- GPU module that exposes JOCL/OpenCL helpers for offloading compute-intensive evaluations
- Extras module with listeners, CSV logging, and ready-made evolution monitors

## Documentation Hub

| Resource | Description |
|----------|-------------|
| [Quick Start Guide](https://genetics4j.org/docs/quickstart.html) | Minimal setup instructions |
| [User Manual](https://genetics4j.org) | Full documentation site |
| [API Reference](https://genetics4j.org/apidocs/index.html) | Generated Javadoc |
| [Examples Gallery](https://genetics4j.org/samples/) | End-to-end walkthroughs |
| [Reports](https://genetics4j.org/gitlog.html) | Build, coverage, and benchmark history |

### Selected Examples

- [Smart Clustering](https://genetics4j.org/samples/docs/clustering.html) — comparing clustering strategies
- [GPU Mixture Models](https://genetics4j.org/samples/docs/mixture_models_on_gpu.html) — GPU-assisted EM variants
- [Fitness Sharing](https://genetics4j.org/samples/docs/fitness_sharing.html) — diversity preservation
- [NEAT XOR](https://genetics4j.org/samples/docs/neat_xor.html) — classic NEAT tutorial example
- [NEAT Streaming Parity](https://genetics4j.org/samples/docs/neat_recurrent_parity.html) — running parity tracker powered by recurrent NEAT
- [NEAT Thrust Controller](https://genetics4j.org/samples/docs/neat_recurrent_control.html) — closed-loop control that infers hidden velocity
- [Evolutionary Painting](https://genetics4j.org/samples/docs/evolutionary_painting.html) — artistic workloads on GPUs

## Architecture

Genetics4j ships as a Maven multi-module project:

```
genetics4j/
├── core/     # Chromosomes, operators, EASystem
├── gp/       # Strongly typed tree GP
├── moo/      # Multi-objective algorithms
├── neat/     # NEAT data structures and evaluators
├── gpu/      # JOCL/OpenCL helpers and kernels
├── extras/   # CSV logging, listeners, utilities
└── samples/  # Example applications and walkthroughs
```

Each module can be built independently with `mvn test -pl <module>` or combined through the root POM.

## Contributing

- [Open an issue](https://gitlab.com/bmahe/genetics4j/-/issues) for bug reports or feature requests
- Fork the project and create a topic branch (`git checkout -b feature/my-change`)
- Add tests alongside code changes and run `mvn test`
- Submit a merge request with a short description of the motivation and approach

## Communication

- Documentation: [genetics4j.org](https://genetics4j.org)
- Issue tracker: [GitLab Issues](https://gitlab.com/bmahe/genetics4j/-/issues)
- Merge requests: [GitLab MRs](https://gitlab.com/bmahe/genetics4j/-/merge_requests)

## License

Apache License 2.0. See [LICENSE](LICENSE) for details.

---

If Genetics4j is useful in your work, consider starring the repository or sharing examples built with it. Feedback from real-world usage directly drives the roadmap.
