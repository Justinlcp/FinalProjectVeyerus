package com.mycompany.finalprojectveyerusjustin;

import java.util.Random;

public class Gene {
    public static final double MIN_SPEED = 0.5, MAX_SPEED = 8;
    public static final double MIN_EFFICIENCY = 0.2, MAX_EFFICIENCY = 5;
    public static final double MIN_SIZE = 0.5, MAX_SIZE = 8;

    private final double speed;
    private final double foodEfficiency;
    private final double size;

    private static final Random RNG = new Random();

    public Gene(double speed, double foodEfficiency, double size) {
        this.speed = clamp(speed, MIN_SPEED, MAX_SPEED);
        this.foodEfficiency = clamp(foodEfficiency, MIN_EFFICIENCY, MAX_EFFICIENCY);
        this.size = clamp(size, MIN_SIZE, MAX_SIZE);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public double getSpeed() { return speed; }
    public double getFoodEfficiency() { return foodEfficiency; }
    public double getSize() { return size; }

    public static Gene crossover(Gene parentA, Gene parentB) {
        double speed = RNG.nextBoolean() ? parentA.speed : parentB.speed;
        double efficiency = RNG.nextBoolean() ? parentA.foodEfficiency : parentB.foodEfficiency;
        double size = RNG.nextBoolean() ? parentA.size : parentB.size;
        return new Gene(speed, efficiency, size);
    }

    public Gene mutate(double rate) {
        double newSpeed = speed + (RNG.nextDouble() - 0.5) * rate;
        double newEfficiency = foodEfficiency + (RNG.nextDouble() - 0.5) * rate;
        double newSize = size + (RNG.nextDouble() - 0.5) * rate;
        return new Gene(newSpeed, newEfficiency, newSize);
    }
}