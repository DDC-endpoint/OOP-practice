package edu.practice.parking.model;

public class WeekendPass extends ParkingPass {
  private int flatCents;

  public WeekendPass(long id, String registration, int flatCents) {
    super(id, registration);
    this.flatCents = flatCents;
  }

  public int getFlatCents() {
    return flatCents;
  }

  @Override
  public int priceCents(int StayMinutes) {
    if (StayMinutes <= 0) {
      throw new IllegalArgumentException("Stay Minutes must be positive");

    } else if (StayMinutes > 480) {
      int additionalHours = ((StayMinutes - 480) + 59) / 60;
      return getFlatCents() + (150 * additionalHours);

    } else {
      return flatCents;
    }
  }
}