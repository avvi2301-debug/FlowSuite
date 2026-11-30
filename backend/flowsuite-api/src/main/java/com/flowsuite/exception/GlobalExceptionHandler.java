package com.flowsuite.exception;

import com.flowsuite.dto.Dtos.ApiResponse;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiResponse<Void>> badRequest(
    IllegalArgumentException ex
  ) {
    return ResponseEntity.badRequest().body(
      new ApiResponse<>(false, null, ex.getMessage())
    );
  }

  @ExceptionHandler(SecurityException.class)
  public ResponseEntity<ApiResponse<Void>> forbidden(SecurityException ex) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
      new ApiResponse<>(false, null, ex.getMessage())
    );
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse<Void>> validation(
    MethodArgumentNotValidException ex
  ) {
    String msg = ex
      .getBindingResult()
      .getFieldErrors()
      .stream()
      .findFirst()
      .map(e -> e.getField() + ": " + e.getDefaultMessage())
      .orElse("Invalid request");
    return ResponseEntity.badRequest().body(
      new ApiResponse<>(false, null, msg)
    );
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<Void>> unexpected(Exception ex) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
      new ApiResponse<>(false, null, "An unexpected error occurred")
    );
  }
}
