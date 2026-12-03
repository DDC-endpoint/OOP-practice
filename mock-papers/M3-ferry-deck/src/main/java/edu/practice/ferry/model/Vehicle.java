package edu.practice.ferry.model;

/** The parent of every vehicle on the ferry. Supplied complete: do not change it. */
public abstract class Vehicle {
    private final long id;
    private final int lengthCm;
    private final int weightKg;

    protected Vehicle(long id, int lengthCm, int weightKg) {
        this.id = id;
        this.lengthCm = lengthCm;
        this.weightKg = weightKg;
    }

    public long getId() { return id; }
    public int getLengthCm() { return lengthCm; }
    public int getWeightKg() { return weightKg; }

    /** Centimetres of deck lane this vehicle needs. */
    public abstract int deckCm();

    /** Boarding priority: a higher number boards first. */
    public abstract int priority();

    /** True if the vehicle carries a hazardous load. Most vehicles do not, so the default is false. */
    public boolean hazardous() { return false; }

    /** The concrete class name, e.g. "Car". Used as a display label only. */
    public String getType() { return getClass().getSimpleName(); }
}
