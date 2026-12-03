package edu.practice.toolhire.model;

public class HandToolHire extends Hire {
  // TODO Task 1: declare a private final int dailyRatePence field and a public getter getDailyRatePence().

  public HandToolHire(long id, String reference, int days, int dailyRatePence) {
    super(id, reference, days);
    // TODO Task 1: reject days <= 0 or dailyRatePence <= 0 (IllegalArgumentException), then store the rate.
  }

  @Override
  public int costPence() {
    // TODO Task 1: dailyRatePence x billable days, where no week of 7 days bills more than 5 days.
    // Use long arithmetic and reject a cost that does not fit in an int.
    throw new UnsupportedOperationException("Task 1: costPence");
  }

  @Override
  public int riskLevel() {
    // TODO Task 1: a hand tool hire is always risk level 1.
    throw new UnsupportedOperationException("Task 1: riskLevel");
  }
}
