package edu.practice.toolhire.service;

import edu.practice.toolhire.model.*;
import edu.practice.toolhire.dto.*;
import edu.practice.toolhire.repo.*;
import edu.practice.toolhire.error.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class HireService {
  private final HireRepository repo;

  public HireService(HireRepository repo) {
    this.repo = repo;
  }

  public Collection<Hire> all() {
    return repo.all();
  }

  public Quote quote(long id) {
    // TODO Task 3: find the hire or throw HireNotFoundException; build the Quote from costPence() and riskLevel().
    throw new UnsupportedOperationException("Task 3: quote");
  }

  public Hire addHandTool(NewHandToolHire body) {
    // TODO Task 3: validate ID, reference, days and rate (IllegalArgumentException); trim the reference and
    // store it in upper case; a duplicate ID or reference -> DuplicateHireException; save and return the new HandToolHire.
    throw new UnsupportedOperationException("Task 3: addHandTool");
  }

  public Quote returnHire(long id) {
    // TODO Task 3: remove the hire and return its final Quote; an unknown ID -> HireNotFoundException.
    throw new UnsupportedOperationException("Task 3: returnHire");
  }

  public HireReport report(int minRisk) {
    // TODO Task 2: keep hires with riskLevel() >= minRisk; sort costPence DESC, then ID ASC; build the HireReport.
    // No concrete type checks. (Task 3: reject minRisk outside 1..3.)
    throw new UnsupportedOperationException("Task 2: report");
  }
}
