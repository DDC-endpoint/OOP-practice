package edu.practice.dispatch.model;

public class AirMission extends DispatchMission {
  private int windPenalty;
  private boolean critical;

  public AirMission(long id, int distanceKm, int loadKg, int windPenalty, boolean critical) {
    super(id, distanceKm, loadKg);
    this.windPenalty = windPenalty;
    this.critical = critical;
  }

  public boolean isCritical() {
    return critical;
  }

  public int getWindPenalty() {
    return windPenalty;
  }

  @Override
  public int energyUnits() {
    long energy = Math.max(1L, 3L * getDistanceKm() + 8L * getLoadKg() + 2L * getWindPenalty());
    return Math.toIntExact(energy);
  }

  @Override
  public int priority() {
    if (isCritical()) {
      return 5;
    } else {
      return 2;
    }
  }

  @Override
  public String type() {
    return "AIR";
  }
}
