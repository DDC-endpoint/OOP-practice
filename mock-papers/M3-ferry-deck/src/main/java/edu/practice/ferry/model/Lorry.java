package edu.practice.ferry.model;

public class Lorry extends Vehicle {
    private final int axles;
    private final boolean hazardousLoad;

    public Lorry(long id, int lengthCm, int weightKg, int axles, boolean hazardousLoad) {
        super(id, lengthCm, weightKg);
        this.axles = axles;
        this.hazardousLoad = hazardousLoad;
    }

    public int getAxles() { return axles; }
    public boolean isHazardousLoad() { return hazardousLoad; }

    @Override
    public int deckCm() {
        return Math.toIntExact((long) getLengthCm() + 120 + 40L * axles);
    }

    @Override
    public int priority() {
        return hazardousLoad ? 5 : 3;
    }

    @Override
    public boolean hazardous() {
        return hazardousLoad;
    }
}
