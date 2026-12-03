package edu.practice.parking.service;

import edu.practice.parking.model.*;
import edu.practice.parking.dto.*;
import edu.practice.parking.repo.*;
import edu.practice.parking.error.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ParkingService {
  private final PassRepository repo;

  public ParkingService(PassRepository repo) {
    this.repo = repo;
  }

  public Collection<ParkingPass> all() {
    return repo.all();
  }

  public Quote quote(long id, int minutes) {
    // TODO Task 3: validate stay, return 404 when ID missing, calculate dynamically.
    if (minutes <= 0) {
      throw new IllegalArgumentException("Minutes must be positive: " + minutes);
    }
    ParkingPass pass = repo.get(id);
    if (pass == null) {
      throw new PassNotFoundException(id);
    }
    return toQuote(pass, minutes);
  }

  //  array = [1,3,2,4,5]
  public List<Quote> allQuotes(int minutes) {
    // TODO Task 2: apply priceCents polymorphically; sort by price asc, then ID asc.
    return repo.all().stream()
      .map(pass -> toQuote(pass, minutes))
      .sorted((a, b) -> {
        int byPrice = Integer.compare(a.priceCents(), b.priceCents());
        return byPrice != 0 ? byPrice : Long.compare(a.id(), b.id());
      })
      .toList();
  }

  public ParkingPass addHourly(NewHourlyPass body) {
    // TODO Task 3: validate id, registration, rate and duplicate ID before saving.
    if (body.id() <= 0) {
      throw new IllegalArgumentException("id must be positive");
    }
    if (body.registration() == null || body.registration().isBlank()) {
      throw new IllegalArgumentException("registration must not be blank");
    }
    if (body.rateCents() <= 0) {
      throw new IllegalArgumentException("hourly rate must be positive");
    }
    if (repo.get(body.id()) != null) {
      throw new IllegalArgumentException("duplicate id:" + body.id());
    }

    HourlyPass pass = new HourlyPass(body.id(), body.registration().trim(), body.rateCents());
    repo.save(pass);
    return pass;
  }

  // You may add a private helper method for constructing Quote objects.
  private Quote toQuote(ParkingPass pass, int minutes) {
    return new Quote(
      pass.getId(),
      pass.getRegistration(),
      pass.getClass().getSimpleName(),
      minutes,
      pass.priceCents(minutes));
  }
}
