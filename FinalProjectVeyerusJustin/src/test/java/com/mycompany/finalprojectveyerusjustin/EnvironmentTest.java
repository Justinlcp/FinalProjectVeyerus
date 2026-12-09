package com.mycompany.finalprojectveyerusjustin;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class EnvironmentTest {

    @Test
    void averageSpeedIsTheMeanOfAllOrganisms() {
        Environment env = new Environment(100, 100);
        env.addOrganism(new Organism(0, 0, 50, new Gene(2, 1, 1)));
        env.addOrganism(new Organism(0, 0, 50, new Gene(4, 1, 1)));
        assertEquals(3.0, env.averageSpeed(), 0.0001);
    }

    @Test
    void averagesAreZeroWhenThereAreNoOrganisms() {
        Environment env = new Environment(100, 100);
        assertEquals(0, env.averageSpeed(), 0.0001);
        assertEquals(0, env.averageFoodEfficiency(), 0.0001);
        assertEquals(0, env.averageSize(), 0.0001);
    }
}