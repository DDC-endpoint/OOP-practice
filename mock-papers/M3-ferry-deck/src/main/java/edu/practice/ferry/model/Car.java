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
        // TODO m3-1.1: lengthCm + 60 + 10 x the number of STARTED 500 kg blocks of weightKg (integer ceiling, no floating point).
        // Use long for the intermediate arithmetic and Math.toIntExact for the result, so an overflow throws instead of wrapping.
        throw new UnsupportedOperationException("m3: Task 1.1 Car.deckCm");
    }

    @Override
    public int priority() {
        // TODO m3-1.2: a blue badge -> 4; otherwise 4 or more passengers -> 2; otherwise 1.
        throw new UnsupportedOperationException("m3: Task 1.2 Car.priority");
    }
}
