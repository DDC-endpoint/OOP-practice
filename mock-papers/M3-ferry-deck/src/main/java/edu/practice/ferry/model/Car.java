package edu.practice.ferry.model;

public class Car extends Vehicle {
    private final int passengers;
    private final boolean blueBadge;

    public Car(long id, int lengthCm, int weightKg, int passengers, boolean blueBadge) {
        super(id, lengthCm, weightKg);
        this.passengers = passengers;
        this.blueBadge = blueBadge;
    }

    public int getPassengers() { return passengers; }
    public boolean isBlueBadge() { return blueBadge; }

    @Override
    public int deckCm() {
        long blocks = (getWeightKg() + 499L) / 500;              // started 500 kg blocks, in long so it cannot overflow
        long deck = (long) getLengthCm() + 60 + 10 * blocks;
        return Math.toIntExact(deck);                             // ArithmeticException instead of a silent wrap
    }

    @Override
    public int priority() {
        if (blueBadge) return 4;
        if (passengers >= 4) return 2;
        return 1;
    }
}
