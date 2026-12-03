package edu.practice.festival.model;

public class BandAct extends Act {
    private final int ampBlocks;
    private final boolean headliner;

    public BandAct(long id, int durationMin, int crew, int ampBlocks, boolean headliner) {
        super(id, durationMin, crew);
        this.ampBlocks = ampBlocks;
        this.headliner = headliner;
    }

    public int getAmpBlocks() { return ampBlocks; }
    public boolean isHeadliner() { return headliner; }

    @Override
    public int powerUnits() {
        long blocks = ((long) getDurationMin() + 14) / 15;          // started 15-minute blocks
        long power = 3L * blocks + 6L * ampBlocks + getCrew();
        return Math.toIntExact(power);
    }

    @Override
    public int priority() {
        if (headliner) return 4;
        if (getDurationMin() >= 60) return 3;
        return 1;
    }
}
