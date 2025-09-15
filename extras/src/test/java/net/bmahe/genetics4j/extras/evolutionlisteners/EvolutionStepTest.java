package net.bmahe.genetics4j.extras.evolutionlisteners;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class EvolutionStepTest {

	@Test
	public void validConstructor() {
		assertThrows(NullPointerException.class, () -> EvolutionStep.of(null, 0, 0, null, null, false));
	}
}