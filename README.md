<div align="center">

# 🧬 Genetics4j

**The Ultimate Java Library for Evolutionary Algorithms**

*Unleash the power of evolution to solve complex optimization problems*

[![pipeline status](https://gitlab.com/bmahe/genetics4j/badges/master/pipeline.svg)](https://gitlab.com/bmahe/genetics4j/-/commits/master)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-21+-orange.svg)](https://openjdk.java.net/)
[![Maven Central](https://img.shields.io/badge/Maven%20Central-Available-green.svg)](https://search.maven.org/search?q=genetics4j)

[🚀 Quick Start](https://genetics4j.org/docs/quickstart.html) • [📖 Documentation](https://genetics4j.org) • [💡 Examples](https://genetics4j.org/samples/) • [🔧 API Docs](https://genetics4j.org/apidocs/index.html)

</div>

---

## 🌟 What is Genetics4j?

Genetics4j is a cutting-edge, high-performance Java 21 library that brings the power of **evolutionary computation** to your applications. Whether you're solving complex optimization problems, evolving neural networks, or exploring multi-objective solutions, Genetics4j provides the modern tools you need with enterprise-grade quality and GPU acceleration.

## ⚡ Quick Start

```xml
<dependency>
    <groupId>net.bmahe.genetics4j</groupId>
    <artifactId>core</artifactId>
    <version>4.2</version>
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

## 🎯 Key Features

<table>
<tr>
<td width="50%">

### 🧬 **Genetic Algorithms**
Classic GA with multiple chromosome types:
- BitChromosome for binary problems
- IntChromosome for permutation problems
- DoubleChromosome for real-valued optimization

### 🌳 **Genetic Programming**
Strongly-typed GP with tree evolution:
- Custom function sets
- Type-safe operations
- Automatic code generation

### 🎯 **Multi-Objective Optimization**
Advanced algorithms for complex trade-offs:
- **NSGA-II** - Non-dominated Sorting
- **SPEA-II** - Strength Pareto Evolution

</td>
<td width="50%">

### 🧠 **NEAT Neural Networks**
NeuroEvolution of Augmenting Topologies:
- Evolving network topology
- Automatic complexity growth
- Speciation for diversity

### 🚀 **GPU Acceleration**
Harness parallel computing power:
- **OpenCL** integration
- Multi-GPU support
- 10x+ performance gains

### 🛠️ **Enterprise Ready**
Production-quality features:
- Thread-safe immutable design
- Comprehensive testing (mutation testing!)
- Modular architecture

</td>
</tr>
</table>


## 📚 Documentation Hub

| Resource | Description |
|----------|-------------|
| [🚀 **Quick Start Guide**](https://genetics4j.org/docs/quickstart.html) | Get running in 5 minutes |
| [📖 **User Manual**](https://genetics4j.org) | Complete documentation |
| [🔧 **API Reference**](https://genetics4j.org/apidocs/index.html) | Detailed Javadocs |
| [💡 **Examples Gallery**](https://genetics4j.org/samples/) | Real-world implementations |
| [📊 **Performance Reports**](https://genetics4j.org/gitlog.html) | Test coverage & benchmarks |

### 🎯 Featured Examples

- **[🔍 Smart Clustering](https://genetics4j.org/samples/docs/clustering.html)** - Compare different clustering approaches using evolutionary algorithms
- **[🎲 GPU based Mixture Models](https://genetics4j.org/samples/docs/mixture_models_on_gpu.html)** - Accelerated clustering with mixture models
- **[🎯 Fitness Sharing](https://genetics4j.org/samples/docs/fitness_sharing.html)** - Maintain diversity and escape local optima
- **[🧠 Implementing XOR with NEAT](https://genetics4j.org/samples/docs/neat_xor.html)** - Implement a XOR gate with NeuroEvolution of Augmenting Topologies (_NEAT_)
- **[🎨 Evolutionary Painting with GPUs](https://genetics4j.org/samples/docs/evolutionary_painting.html)** - Generate stunning artwork using genetic algorithms accelerated by GPU computation

## 🏗️ Architecture

Genetics4j follows a **modular design** with 7 specialized modules:

```
🏛️ genetics4j/
├── 🧬 core/          # Foundation: chromosomes, selection, operators
├── 🌳 gp/            # Genetic Programming with strong typing
├── 🎯 moo/           # Multi-Objective: NSGA-II, SPEA-II
├── 🧠 neat/          # NeuroEvolution of Augmenting Topologies (NEAT)
├── 🚀 gpu/           # OpenCL/JOCL GPU acceleration
├── 🛠️ extras/        # Utilities: CSV logging, listeners
└── 💡 samples/       # Real-world example implementations
```

## 🤝 Community & Contributing

<div align="center">

### 💪 Join the Evolution!

We welcome contributions from the community. Whether you're fixing bugs, adding features, or improving documentation, your help makes Genetics4j better for everyone.

[![GitLab Issues](https://img.shields.io/gitlab/issues/open-raw/bmahe/genetics4j.svg)](https://gitlab.com/bmahe/genetics4j/-/issues)
[![MRs Welcome](https://img.shields.io/badge/MRs-welcome-brightgreen.svg)](https://gitlab.com/bmahe/genetics4j/-/merge_requests)

</div>

### 🎯 How to Contribute

1. **🍴 Fork** the repository
2. **🌿 Create** a feature branch (`git checkout -b feature/amazing-feature`)
3. **✨ Commit** your changes (`git commit -m 'Add some amazing feature'`)
4. **🚀 Push** to the branch (`git push origin feature/amazing-feature`)
5. **📝 Open** a Pull Request

### 💬 Get Help & Connect

- 🐛 **Bug Reports**: [Open an issue](https://gitlab.com/bmahe/genetics4j/-/issues)
- 💡 **Feature Requests**: [Suggest enhancements](https://gitlab.com/bmahe/genetics4j/-/issues)
- 📧 **Questions**: Check our [documentation](https://genetics4j.org) first
- 🌐 **Website**: [genetics4j.org](https://genetics4j.org)

## 📄 License

**Apache License 2.0** - feel free to use Genetics4j in commercial and open-source projects!

---

<div align="center">

**⭐ Star us on GitLab if Genetics4j helps your project!**

*Built with ❤️ for the evolutionary computation community*

</div>
