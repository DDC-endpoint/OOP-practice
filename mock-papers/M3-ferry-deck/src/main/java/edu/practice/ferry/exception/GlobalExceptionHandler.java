package edu.practice.ferry.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // TODO m3-3.3: map IllegalArgumentException -> HTTP 400 with new ErrorResponse("BAD_REQUEST", message).
    // TODO m3-3.3: map VehicleNotFoundException -> HTTP 404 with new ErrorResponse("NOT_FOUND", message).
}
