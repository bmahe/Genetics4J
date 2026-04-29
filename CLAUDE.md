# AGENTS.md

This file provides guidance when working with code in this repository.

## Project Overview

Genetics4j is a comprehensive Java library for Evolutionary Algorithms including Genetic Algorithms, Genetic Programming, Multi-Objective Optimization (NSGA-II, SPEA-II), NEAT neural networks, and GPU-accelerated computations using OpenCL.

## Build Commands

**Prerequisite:**
- Java 21+

**Core Development Commands:**
- `mvn clean compile` - Compile all modules
- `mvn test` - Run unit tests across all modules
- `mvn verify` - Run the full verification lifecycle, including unit tests, Failsafe verification, and mutation testing (PITest)
- `mvn clean install` - Full build and install to local repository
- `mvn site` - Generate project documentation and reports

**Testing Commands:**
- `mvn test -pl core` - Run tests for specific module (replace 'core' with target module)
- `mvn verify -DskipPITests=true` - Skip mutation testing for faster builds
- `mvn failsafe:integration-test` - Run the Failsafe integration-test phase directly when integration tests are present

**Quality Assurance:**
- `mvn jacoco:report` - Generate code coverage reports
- `mvn org.pitest:pitest-maven:mutationCoverage` - Run mutation testing explicitly

## Multi-Module Architecture

The project is structured as a Maven multi-module project with 7 modules:

- **core**: Foundation module with `EASystem`, chromosome types (`BitChromosome`, `IntChromosome`, `DoubleChromosome`, `FloatChromosome`, `TreeChromosome`), selection strategies, crossover/mutation operators, and replacement policies
- **gp**: Genetic Programming with strongly-typed GP support and tree-based operations  
- **moo**: Multi-Objective Optimization (NSGA-II, SPEA-II) with Pareto front utilities
- **neat**: NeuroEvolution of Augmenting Topologies for neural network evolution
- **gpu**: GPU-accelerated genetic algorithms using OpenCL/JOCL
- **extras**: Additional utilities like CSV logging and extended evolution listeners
- **samples**: Example implementations demonstrating library capabilities

## Key Design Patterns

**Strategy Pattern Implementation**: The library extensively uses strategy patterns for:
- Selection strategies (Tournament, Roulette Wheel, Proportional Tournament)  
- Crossover operations (SinglePoint, MultiPoint, Order, Edge Recombination)
- Mutation policies (RandomMutation, CreepMutation, SwapMutation)
- Replacement strategies (Elitism, Generational, DeleteNLast)

**Configuration-Driven Setup**: Use builders for EASystem configuration:
```java
EAConfiguration<Integer> config = new EAConfiguration.Builder<Integer>()
    .chromosomeSpecs(chromosomeSpec)
    .parentSelectionPolicy(parentSelection)
    .combinationPolicy(combinationPolicy)
    .mutationPolicies(mutationPolicy)
    .fitness(fitnessEvaluator)
    .build();
```

## Core Workflow Pattern

1. **Define Problem**: Create chromosome specification and fitness evaluator
2. **Configure EA**: Set up selection, crossover, mutation, and replacement strategies  
3. **Create System**: Build EASystem with configuration and execution context
4. **Execute**: Run evolution with population size and termination conditions
5. **Monitor**: Use evolution listeners for real-time monitoring and logging

## Development Practices

**Testing**: Uses JUnit 5 + Mockito with comprehensive mutation testing via PITest. The project maintains high test quality standards with mutation testing enabled by default.

**Immutability**: Extensively uses `@Value` from Immutables library for thread-safe, immutable data structures throughout the API.

**Type Safety**: Heavily parameterized with generic types. Pay attention to chromosome type constraints when implementing new components.

**Parallel Execution**: The library supports multi-threaded execution. Be aware of thread safety requirements when extending core components.

**GPU Support**: OpenCL integration requires careful memory management and kernel compilation. GPU module provides abstractions for device selection and kernel execution.

## Commit Guidance

- Stage every file relevant to the change before committing; no partial code/doc updates.
- Use a single commit per logical change.

Commit messages must cover:

- A concise subject line that summarizes the change (ideally 50ish characters, present tense, no period).
- Optional body paragraphs explaining the purpose and benefits of the change and any noteworthy side effects or caveats; wrap at ~120 characters for readability.
- If helpful, references to issues/tickets or testing evidence (e.g., “Fixes #123” or “Tests: mvn test”).
- Mention both code and documentation impact when applicable.
 
