package edu.practice.dispatch.service;

import edu.practice.dispatch.model.*;
import edu.practice.dispatch.dto.*;
import edu.practice.dispatch.repo.*;
import edu.practice.dispatch.error.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DispatchService {
  private final MissionRepository repo;

  public DispatchService(MissionRepository repo) {
    this.repo = repo;
  }

  public Collection<DispatchMission> all() {
    return repo.all();
  }

  public int energy(long id) {
    // TODO Task 3: retrieve and calculate energy; raise MissionNotFoundException if absent.
    throw new UnsupportedOperationException("Task 3");
  }

  public DispatchMission addAir(NewAirMission request) {
    // TODO Task 3: validate numerical values and unique ID; calculate once to reject overflow.
    throw new UnsupportedOperationException("Task 3");
  }

  public DispatchPlan plan(int capacity, boolean urgentOnly) {
    // TODO Task 2: filter optional urgent missions (priority >=3), sort priority DESC,
    // energy ASC, ID ASC; select greedily if energy fits; preserve skipped IDs.
    List<DispatchMission> missions = repo.all().stream()
      .filter(mission -> !urgentOnly || mission.priority() >= 3)
      .sorted(
        Comparator.comparing(DispatchMission::priority).reversed()
          .thenComparingInt(DispatchMission::energyUnits)
          .thenComparingLong(DispatchMission::getId)
      ).toList();

    List<PlanLine> selected = new ArrayList<>();
    List<Long> skipped = new ArrayList<>();
    int energyUsed = 0;
    int energyRemaining = capacity;

    for (DispatchMission mission : missions) {
      int cost = mission.energyUnits();
      if (cost <= energyRemaining) {
        selected.add(new PlanLine(mission.getId(), mission.type(), mission.priority(), cost));
        energyUsed += cost;
        energyRemaining -= cost;
      } else {
        skipped.add(mission.getId());
      }
    }
    return new DispatchPlan(capacity, energyUsed, energyRemaining, selected, skipped);
  }

}
