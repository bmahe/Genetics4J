package net.bmahe.genetics4j.neat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Test;

class RecurrentNetworkTest {

    public static final Logger logger = LogManager.getLogger(RecurrentNetworkTest.class);

    @Test
    void recurrentNetworkConvergesWithFeedback() {
        final var connections = List.of(Connection.of(0, 2, 1.0f, true, 0),
                Connection.of(2, 1, 1.0f, true, 1),
                Connection.of(1, 2, 0.5f, true, 2));

        final var recurrentNetwork = new RecurrentNetwork(Set.of(0),
                Set.of(1),
                connections,
                Activations.identityFloat,
                32,
                1e-4f,
                0.0f);

        final Map<Integer, Float> outputs = recurrentNetwork.compute(Map.of(0, 1.0f));
        assertEquals(2.0f, outputs.get(1), 1e-3f);
    }

    @Test
    void recurrentNetworkResetsBetweenComputations() {
        final var connections = List.of(Connection.of(0, 2, 1.0f, true, 0),
                Connection.of(2, 1, 1.0f, true, 1),
                Connection.of(1, 2, 0.5f, true, 2));

        final var recurrentNetwork = new RecurrentNetwork(Set.of(0),
                Set.of(1),
                connections,
                Activations.identityFloat,
                32,
                1e-4f,
                0.0f);

        final Map<Integer, Float> outputsFirstCall = recurrentNetwork.compute(Map.of(0, 1.0f));
        assertEquals(2.0f, outputsFirstCall.get(1), 1e-3f);

        final Map<Integer, Float> outputsSecondCall = recurrentNetwork.compute(Map.of(0, 0.0f));
        assertEquals(0.0f, outputsSecondCall.get(1), 1e-3f);
    }

	@Test
	void recurrentNetworkMatchesFeedForwardOnAcyclicGraphs() {
		final var connections = List.of(Connection.of(0, 3, 0.2f, true, 0),
                Connection.of(3, 4, -0.2f, true, 1),
                Connection.of(1, 3, 1.5f, true, 2),
                Connection.of(4, 2, -4.1f, true, 3));

        final var inputs = Map.of(0, 1.0f, 1, 1.0f);

        final var feedForwardNetwork = new FeedForwardNetwork(Set.of(0, 1),
                Set.of(2),
                connections,
                Activations.tanhFloat);

        final var recurrentNetwork = new RecurrentNetwork(Set.of(0, 1),
                Set.of(2),
                connections,
                Activations.tanhFloat,
                4,
                1e-5f,
                0.0f);

        final Map<Integer, Float> feedForwardOutput = feedForwardNetwork.compute(inputs);
        final Map<Integer, Float> recurrentOutput = recurrentNetwork.compute(inputs);

		assertEquals(feedForwardOutput.get(2), recurrentOutput.get(2), 1e-6f);
	}

	@Test
	void recurrentNetworkIgnoresDisabledConnections() {
		final var connections = List.of(Connection.of(0, 2, 1.0f, true, 0),
				Connection.of(2, 1, 1.0f, true, 1),
				Connection.of(1, 2, 10.0f, false, 2)); // Disabled feedback should not affect output

		final var recurrentNetwork = new RecurrentNetwork(Set.of(0),
				Set.of(1),
				connections,
				Activations.identityFloat,
				8,
				1e-4f,
				0.0f);

		final Map<Integer, Float> outputs = recurrentNetwork.compute(Map.of(0, 1.0f));
		assertEquals(1.0f, outputs.get(1));
	}

	@Test
	void stepMaintainsStateAcrossTimesteps() {
		final var connections = List.of(Connection.of(0, 1, 1.0f, true, 0),
				Connection.of(1, 1, 0.5f, true, 1));

		final var recurrentNetwork = new RecurrentNetwork(Set.of(0),
				Set.of(1),
				connections,
				Activations.identityFloat,
				1,
				1e-4f,
				0.0f);

		recurrentNetwork.resetState();
		final Map<Integer, Float> firstStep = recurrentNetwork.step(Map.of(0, 1.0f));
		assertEquals(1.0f, firstStep.get(1));

		final Map<Integer, Float> secondStep = recurrentNetwork.step(Map.of(0, 0.0f));
		assertEquals(0.5f, secondStep.get(1));

		recurrentNetwork.resetState();
		final Map<Integer, Float> afterReset = recurrentNetwork.step(Map.of(0, 0.0f));
		assertEquals(0.0f, afterReset.get(1));
	}
}
