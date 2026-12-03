package edu.practice.ferry.model;

/** Response of GET /vehicles/{id}/deck, e.g. {"deckCm":540}. A plain class: Jackson reads the getter. */
public class DeckResponse {
    private final int deckCm;

    public DeckResponse(int deckCm) { this.deckCm = deckCm; }

    public int getDeckCm() { return deckCm; }
}
