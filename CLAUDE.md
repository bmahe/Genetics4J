# AGENTS.md

This file provides guidance when working with code in this repository.

## Toolchain and build system
- Java 21 is required (`pom.xml` sets `<java.version>21</java.version>`).
- Root project is a Maven multi-module build (`pom.xml`) with modules: `core`, `gp`, `moo`, `samples`, `extras`, `gpu`, `neat`.

## Commands used in day-to-day development
- Compile everything: `mvn clean compile`
- Run all unit tests: `mvn test`
- Run one module tests: `mvn test -pl core`
- Run one test class in one module: `mvn -pl core -Dtest=EASystemTest test`
- Run one test method: `mvn -pl core -Dtest=EASystemTest#evolve test`
- Full verification (includes PITest via `verify` phase): `mvn verify`
- Faster verify without mutation testing: `mvn verify -DskipPITests=true`
- Run mutation testing directly: `mvn org.pitest:pitest-maven:mutationCoverage`
- Generate coverage/site reports: `mvn jacoco:report` and `mvn site`
- Formatting/linting entrypoint used by this repo: `mvn spotless:check` (or `mvn spotless:apply`)

## Big-picture architecture
### Module dependency shape
- `core` is the runtime foundation (genotypes/chromosomes, selection, mutation, combination, replacement, execution context, orchestration).
- `gp`, `moo`, `gpu`, `neat`, and `extras` all depend on `core` and contribute specialized operators/handlers.
- `samples` depends on all feature modules and is the integration/demo surface for docs and examples.

### Runtime orchestration flow
- `core/src/main/java/net/bmahe/genetics4j/core/EASystemFactory.java` wires strategy resolvers + evaluator and builds `EASystem`.
- `core/src/main/java/net/bmahe/genetics4j/core/EASystem.java` runs the evolutionary loop: initialize population → evaluate → select/combine/mutate offspring → replacement → termination.
- Configuration is split between:
  - algorithm spec (`EAConfiguration` / `EAConfigurationBulkAsync`) in `core/.../spec`
  - execution wiring (`EAExecutionContext`) in `core/.../spec`

### Extension mechanism (important for cross-module changes)
- `AbstractEAExecutionContext` assembles default handlers and then augments them via `ServiceLoader` for:
  - selection handlers
  - mutation handlers
  - combination handlers
  - replacement handlers
  - chromosome mutation handlers
- The `serviceloader-maven-plugin` in the parent and module POMs generates service registrations; modules like `gp`, `moo`, and `neat` add their own implementations through this path.
- NEAT also uses a dedicated service-loaded locator for parent-comparison policies (`neat/.../ParentComparisonHandlerLocator.java`).

### Fitness evaluation modes
- Synchronous evaluator: `EASystemFactory.from(EAConfiguration, EAExecutionContext, ...)`
- Bulk async evaluator for batched/external compute: `from(EAConfigurationBulkAsync, ...)`
- Virtual-thread evaluator (Java 21+): `fromWithVirtualThreads(...)`
- Pick the mode before touching operator code; evaluator choice affects expected threading and performance behavior.

## Docs and examples pipeline
- `samples` is not only demo code; it is used heavily during `mvn site` to generate artifacts/plots for published docs.
- Root `src/site` holds site-level documentation content and report integration.

## Java code style
- Avoid `continue` and `break` statements. Prefer structured conditionals, loop conditions, helper methods, or early
  method returns where appropriate.

## Commit guidance used in this repository
- Stage every file relevant to a logical change (avoid partial updates).
- Prefer one commit per logical change.
- Commit message format:
  - concise present-tense subject line (no trailing period)
  - optional wrapped body (~120 cols) with motivation/impact
  - include testing evidence when useful (for example: `Tests: mvn test`)
