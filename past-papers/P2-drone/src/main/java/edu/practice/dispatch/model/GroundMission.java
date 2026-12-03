package edu.practice.dispatch.model;

public class GroundMission extends DispatchMission {
  private final boolean medical;

  public GroundMission(long id, int distanceKm, int loadKg, boolean medical) {
    super(id, distanceKm, loadKg);
    this.medical = medical;
  }

  public boolean isMedical() {
    return this.medical;
  }

  @Override
  public int energyUnits() {
    // TODO Task 1: energy = 2*distanceKm + 5*loadKg; avoid integer overflow.
    long energyLong = Math.max(1L, (2L * getDistanceKm() + 5L * getLoadKg()));
    return Math.toIntExact(energyLong);
  }

  @Override
  public int priority() { // TODO Task 1: medical=3, otherwise=1.
    if (isMedical()) {
      return 3;
    } else {
      return 1;
    }
  }

  @Override
  public String type(){
    return "Ground";
  }
}
