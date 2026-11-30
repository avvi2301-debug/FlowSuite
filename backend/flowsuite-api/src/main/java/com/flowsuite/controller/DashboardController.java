package com.flowsuite.controller;

import com.flowsuite.dto.Dtos.*;
import com.flowsuite.repository.*;
import com.flowsuite.service.TenantService;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

  private final ProjectRepository projects;
  private final TaskRepository tasks;
  private final CustomerRepository customers;
  private final MembershipRepository memberships;
  private final SubscriptionRepository subscriptions;
  private final TenantService tenant;

  public DashboardController(
    ProjectRepository projects,
    TaskRepository tasks,
    CustomerRepository customers,
    MembershipRepository memberships,
    SubscriptionRepository subscriptions,
    TenantService tenant
  ) {
    this.projects = projects;
    this.tasks = tasks;
    this.customers = customers;
    this.memberships = memberships;
    this.subscriptions = subscriptions;
    this.tenant = tenant;
  }

  @GetMapping
  public ApiResponse<DashboardData> dashboard() {
    Long oid = tenant.organizationId();
    var sub = subscriptions.findByOrganizationId(oid).orElseThrow();
    Map<String, Object> plan = new LinkedHashMap<>();
    plan.put("name", sub.getPlan().getName());
    plan.put("price", sub.getPlan().getPrice());
    plan.put("status", sub.getStatus());
    plan.put("renewalDate", sub.getRenewalDate());
    var data = new DashboardData(
      memberships.countByOrganizationId(oid),
      projects.countByOrganizationId(oid),
      customers.countByOrganizationId(oid),
      tasks.countByOrganizationId(oid),
      tasks.countByOrganizationIdAndStatus(oid, "To Do") +
        tasks.countByOrganizationIdAndStatus(oid, "In Progress"),
      tasks.countByOrganizationIdAndStatus(oid, "Done"),
      projects
        .findByOrganizationId(oid)
        .stream()
        .filter(p -> !"Completed".equals(p.getStatus()))
        .count(),
      plan
    );
    return ApiResponse.ok(data);
  }

  @GetMapping("/audit")
  public ApiResponse<List<com.flowsuite.entity.AuditLog>> audit(
    com.flowsuite.repository.AuditLogRepository repo
  ) {
    return ApiResponse.ok(
      repo.findByOrganizationIdOrderByTimestampDesc(tenant.organizationId())
    );
  }
}
