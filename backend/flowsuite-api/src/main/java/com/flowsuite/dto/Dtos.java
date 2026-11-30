package com.flowsuite.dto;

import jakarta.validation.constraints.*;
import java.util.Map;

public interface Dtos {
  record RegisterRequest(
    @NotBlank String fullName,
    @Email @NotBlank String email,
    @Size(min = 8) String password,
    @NotBlank String organizationName
  ) {}

  record LoginRequest(
    @Email @NotBlank String email,
    @NotBlank String password
  ) {}

  record AuthResponse(
    String token,
    String refreshToken,
    Long userId,
    Long organizationId,
    String role,
    String organizationName,
    String fullName
  ) {}

  record ProjectRequest(
    @NotBlank String name,
    String description,
    String startDate,
    String dueDate,
    String status,
    String priority,
    Integer progress
  ) {}

  record TaskRequest(
    @NotBlank String title,
    String description,
    @NotNull Long projectId,
    Long assigneeId,
    String priority,
    String status,
    String startDate,
    String dueDate
  ) {}

  record CustomerRequest(
    @NotBlank String name,
    String companyName,
    @Email String email,
    String phone,
    String address,
    String notes
  ) {}

  record ApiResponse<T>(boolean success, T data, String message) {
    public static <T> ApiResponse<T> ok(T data) {
      return new ApiResponse<>(true, data, null);
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
      return new ApiResponse<>(true, data, message);
    }
  }

  record DashboardData(
    long employees,
    long projects,
    long customers,
    long tasks,
    long pendingTasks,
    long completedTasks,
    long activeProjects,
    Map<String, Object> plan
  ) {}
}
