package com.flowsuite.controller;

import com.flowsuite.dto.Dtos.ApiResponse;
import com.flowsuite.entity.*;
import com.flowsuite.repository.*;
import com.flowsuite.service.TenantService;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

  private final PlanRepository plans;
  private final SubscriptionRepository subscriptions;
  private final TenantService tenant;

  public SubscriptionController(
    PlanRepository plans,
    SubscriptionRepository subscriptions,
    TenantService tenant
  ) {
    this.plans = plans;
    this.subscriptions = subscriptions;
    this.tenant = tenant;
  }

  @GetMapping("/plans")
  public ApiResponse<List<Plan>> plans() {
    return ApiResponse.ok(plans.findAll());
  }

  @GetMapping("/current")
  public ApiResponse<Subscription> current() {
    return ApiResponse.ok(
      subscriptions.findByOrganizationId(tenant.organizationId()).orElseThrow()
    );
  }

  @PostMapping("/change/{planName}")
  public ApiResponse<Subscription> change(@PathVariable String planName) {
    Plan plan = plans
      .findByName(planName.toUpperCase())
      .orElseThrow(() -> new IllegalArgumentException("Unknown plan"));
    Subscription sub = subscriptions
      .findByOrganizationId(tenant.organizationId())
      .orElseThrow();
    sub.setPlan(plan);
    subscriptions.save(sub);
    return ApiResponse.ok(sub, "Subscription changed to " + plan.getName());
  }
}
