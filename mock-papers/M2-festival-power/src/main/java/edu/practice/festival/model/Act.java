package edu.practice.festival.model;

/** One act on the festival stage. Supplied and complete: do not change it. */
public abstract class Act {
    private final long id;
    private final int durationMin;
    private final int crew;

    protected Act(long id, int durationMin, int crew) {
        this.id = id;
        this.durationMin = durationMin;
        this.crew = crew;
    }

    public long getId() { return id; }
    public int getDurationMin() { return durationMin; }
    public int getCrew() { return crew; }

    /** The concrete class name as a label, e.g. "BandAct". Jackson shows it as "type". */
    public String getType() { return getClass().getSimpleName(); }

    /** Power units the act draws from the stage budget. */
    public abstract int powerUnits();

    /** Booking priority: a higher number is considered first. */
    public abstract int priority();
}
