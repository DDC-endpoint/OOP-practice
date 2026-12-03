package edu.practice.festival.model;

/** Response of GET /acts/{id}/power, e.g. {"powerUnits":28}. A plain class: Jackson turns the getter into a JSON field. */
public class PowerReading {
    private final int powerUnits;

    public PowerReading(int powerUnits) { this.powerUnits = powerUnits; }

    public int getPowerUnits() { return powerUnits; }
}
