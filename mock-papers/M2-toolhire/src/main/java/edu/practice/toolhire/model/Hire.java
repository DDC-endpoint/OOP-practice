package edu.practice.toolhire.model;

public abstract class Hire {
  private final long id;
  private final String reference;
  private final int days;

  protected Hire(long id, String reference, int days) {
    this.id = id;
    this.reference = reference;
    this.days = days;
  }

  public long getId() {
    return id;
  }

  public String getReference() {
    return reference;
  }

  public int getDays() {
    return days;
  }

  /** The total hire cost in pence. */
  public abstract int costPence();

  /** 1 = low risk, 2 = medium, 3 = high. */
  public abstract int riskLevel();
}
