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
        // TODO m2-1.1: return 3 x (started 15-minute blocks of durationMin) + 6 x ampBlocks + crew.
        // Integer ceiling (no floating point), long intermediates, then Math.toIntExact.
        throw new UnsupportedOperationException("m2: Task 1.1 BandAct.powerUnits");
    }

    @Override
    public int priority() {
        // TODO m2-1.2: a headliner is 4; otherwise durationMin >= 60 is 3; everything else is 1.
        throw new UnsupportedOperationException("m2: Task 1.2 BandAct.priority");
    }
}
