package edu.practice.festival.model;

public class DjSet extends Act {
    private final int decks;
    private final boolean encore;

    public DjSet(long id, int durationMin, int crew, int decks, boolean encore) {
        super(id, durationMin, crew);
        this.decks = decks;
        this.encore = encore;
    }

    public int getDecks() { return decks; }
    public boolean isEncore() { return encore; }

    @Override
    public int powerUnits() {
        long blocks = ((long) getDurationMin() + 9) / 10;           // started 10-minute blocks
        long power = 2L * blocks + 5L * decks + getCrew();
        return Math.toIntExact(power);
    }

    @Override
    public int priority() {
        return encore ? 5 : 2;
    }
}
