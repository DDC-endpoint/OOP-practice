package edu.practice.ferry.model;

/** One selected vehicle in a LoadPlan. A plain class: Jackson turns the getters into JSON fields. */
public class LoadLine {
    private final long id;
    private final String type;
    private final int priority;
    private final int deckCm;
    private final int weightKg;

    public LoadLine(long id, String type, int priority, int deckCm, int weightKg) {
        this.id = id;
        this.type = type;
        this.priority = priority;
        this.deckCm = deckCm;
        this.weightKg = weightKg;
    }

    public long getId() { return id; }
    public String getType() { return type; }
    public int getPriority() { return priority; }
    public int getDeckCm() { return deckCm; }
    public int getWeightKg() { return weightKg; }
}
