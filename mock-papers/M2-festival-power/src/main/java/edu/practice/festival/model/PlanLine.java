package edu.practice.festival.model;

/** One selected act in a StagePlan. A plain class: Jackson turns the getters into JSON fields. */
public class PlanLine {
    private final long id;
    private final String type;
    private final int priority;
    private final int powerUnits;

    public PlanLine(long id, String type, int priority, int powerUnits) {
        this.id = id;
        this.type = type;
        this.priority = priority;
        this.powerUnits = powerUnits;
    }

    public long getId() { return id; }
    public String getType() { return type; }
    public int getPriority() { return priority; }
    public int getPowerUnits() { return powerUnits; }
}
