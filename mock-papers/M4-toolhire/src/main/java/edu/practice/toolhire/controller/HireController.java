package edu.practice.toolhire.controller;

import edu.practice.toolhire.service.*;
import edu.practice.toolhire.model.*;
import edu.practice.toolhire.dto.*;

import java.util.*;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hires")
public class HireController {
  private final HireService service;

  public HireController(HireService service) {
    this.service = service;
  }

  @GetMapping
  public Collection<Hire> list() {
    return service.all();
  }

  // TODO Task 4: GET /{id}/quote, POST /hand (HTTP 201 with the created hire),
  // GET /report?minRisk=... where minRisk defaults to 1, and DELETE /{id} (HTTP 204, no body).
  // Delegate all logic to the service.
}
