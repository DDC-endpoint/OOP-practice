package edu.practice.ferry.model;

import java.util.List;

/** Response of GET /vehicles/load. A plain class: Jackson turns the getters into JSON fields. */
public class LoadPlan {
    private final int deckCm;
    private final int deckUsed;
    private final int deckRemaining;
    private final int maxWeightKg;
    private final int weightUsed;
    private final int weightRemaining;
    private final List<LoadLine> selected;
    private final List<Long> skipped;

    public LoadPlan(int deckCm, int deckUsed, int deckRemaining, int maxWeightKg, int weightUsed, int weightRemaining,
                    List<LoadLine> selected, List<Long> skipped) {
        this.deckCm = deckCm;
        this.deckUsed = deckUsed;
        this.deckRemaining = deckRemaining;
        this.maxWeightKg = maxWeightKg;
        this.weightUsed = weightUsed;
        this.weightRemaining = weightRemaining;
        this.selected = List.copyOf(selected);
        this.skipped = List.copyOf(skipped);
    }

    public int getDeckCm() { return deckCm; }
    public int getDeckUsed() { return deckUsed; }
    public int getDeckRemaining() { return deckRemaining; }
    public int getMaxWeightKg() { return maxWeightKg; }
    public int getWeightUsed() { return weightUsed; }
    public int getWeightRemaining() { return weightRemaining; }
    public List<LoadLine> getSelected() { return selected; }
    public List<Long> getSkipped() { return skipped; }
}
