package edu.practice.toolhire.error;

import edu.practice.toolhire.dto.ApiError;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {
  // TODO Task 3: map IllegalArgumentException -> HTTP 400, HireNotFoundException -> HTTP 404 and
  // DuplicateHireException -> HTTP 409. Each body is an ApiError with BAD_REQUEST, NOT_FOUND or CONFLICT.
}
