package edu.practice.festival.model;

/** Request body of POST /acts/dj. A plain class: Jackson uses the no-arg constructor and the setters. */
public class NewDjSet {
    private long id;
    private int durationMin;
    private int crew;
    private int decks;
    private boolean encore;

    public NewDjSet() { }

    public NewDjSet(long id, int durationMin, int crew, int decks, boolean encore) {
        this.id = id;
        this.durationMin = durationMin;
        this.crew = crew;
        this.decks = decks;
        this.encore = encore;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public int getDurationMin() { return durationMin; }
    public void setDurationMin(int durationMin) { this.durationMin = durationMin; }
    public int getCrew() { return crew; }
    public void setCrew(int crew) { this.crew = crew; }
    public int getDecks() { return decks; }
    public void setDecks(int decks) { this.decks = decks; }
    public boolean isEncore() { return encore; }
    public void setEncore(boolean encore) { this.encore = encore; }
}
