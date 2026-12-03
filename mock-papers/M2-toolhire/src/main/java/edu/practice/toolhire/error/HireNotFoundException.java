package edu.practice.toolhire.error;

public class HireNotFoundException extends RuntimeException {
  public HireNotFoundException(long id) {
    super("Hire not found: " + id);
  }
}
