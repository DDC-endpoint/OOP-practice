package edu.practice.ferry.exception;

public class VehicleNotFoundException extends RuntimeException {
    public VehicleNotFoundException(long id) {
        super("Vehicle not found: " + id);
    }
}
