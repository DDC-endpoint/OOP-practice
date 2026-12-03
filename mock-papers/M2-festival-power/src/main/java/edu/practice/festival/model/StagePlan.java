package edu.practice.festival.model;

import java.util.List;

/** Response of GET /acts/plan. A plain class: Jackson turns the getters into JSON fields. */
public class StagePlan {
    private final int budget;
    private final int powerUsed;
    private final int powerRemaining;
    private final List<PlanLine> selected;
    private final List<Long> skipped;

    public StagePlan(int budget, int powerUsed, int powerRemaining, List<PlanLine> selected, List<Long> skipped) {
        this.budget = budget;
        this.powerUsed = powerUsed;
        this.powerRemaining = powerRemaining;
        this.selected = List.copyOf(selected);
        this.skipped = List.copyOf(skipped);
    }

    public int getBudget() { return budget; }
    public int getPowerUsed() { return powerUsed; }
    public int getPowerRemaining() { return powerRemaining; }
    public List<PlanLine> getSelected() { return selected; }
    public List<Long> getSkipped() { return skipped; }
}
