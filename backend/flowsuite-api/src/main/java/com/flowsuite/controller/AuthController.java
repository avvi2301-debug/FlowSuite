package com.flowsuite.controller;

import com.flowsuite.dto.Dtos.*;
import com.flowsuite.entity.*;
import com.flowsuite.repository.*;
import com.flowsuite.security.JwtService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final UserRepository users;
  private final OrganizationRepository organizations;
  private final MembershipRepository memberships;
  private final PlanRepository plans;
  private final SubscriptionRepository subscriptions;
  private final PasswordEncoder encoder;
  private final JwtService jwt;

  public AuthController(
    UserRepository users,
    OrganizationRepository organizations,
    MembershipRepository memberships,
    PlanRepository plans,
    SubscriptionRepository subscriptions,
    PasswordEncoder encoder,
    JwtService jwt
  ) {
    this.users = users;
    this.organizations = organizations;
    this.memberships = memberships;
    this.plans = plans;
    this.subscriptions = subscriptions;
    this.encoder = encoder;
    this.jwt = jwt;
  }

  @PostMapping("/register")
  public ApiResponse<AuthResponse> register(
    @Valid @RequestBody RegisterRequest r
  ) {
    if (
      users.existsByEmail(r.email().toLowerCase())
    ) throw new IllegalArgumentException(
      "An account with this email already exists"
    );
    User u = new User();
    u.setFullName(r.fullName());
    u.setEmail(r.email().toLowerCase());
    u.setPasswordHash(encoder.encode(r.password()));
    u = users.save(u);
    Organization o = new Organization();
    o.setName(r.organizationName());
    o.setSlug(
      r.organizationName().toLowerCase().replaceAll("[^a-z0-9]+", "-") +
        "-" +
        UUID.randomUUID().toString().substring(0, 6)
    );
    o = organizations.save(o);
    Membership m = new Membership();
    m.setUser(u);
    m.setOrganization(o);
    m.setRole("OWNER");
    memberships.save(m);
    Subscription s = new Subscription();
    s.setOrganization(o);
    s.setPlan(plans.findByName("FREE").orElseThrow());
    subscriptions.save(s);
    String token = jwt.generate(u.getId(), u.getEmail(), o.getId(), "OWNER");
    return ApiResponse.ok(
      new AuthResponse(
        token,
        UUID.randomUUID().toString(),
        u.getId(),
        o.getId(),
        "OWNER",
        o.getName(),
        u.getFullName()
      )
    );
  }

  @PostMapping("/login")
  public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest r) {
    User u = users
      .findByEmail(r.email().toLowerCase())
      .orElseThrow(() ->
        new IllegalArgumentException("Invalid email or password")
      );
    if (
      !encoder.matches(r.password(), u.getPasswordHash())
    ) throw new IllegalArgumentException("Invalid email or password");
    Membership m = memberships
      .findAll()
      .stream()
      .filter(x -> x.getUser().getId().equals(u.getId()))
      .findFirst()
      .orElseThrow(() ->
        new IllegalArgumentException("No organization membership")
      );
    Organization o = m.getOrganization();
    String token = jwt.generate(
      u.getId(),
      u.getEmail(),
      o.getId(),
      m.getRole()
    );
    return ApiResponse.ok(
      new AuthResponse(
        token,
        UUID.randomUUID().toString(),
        u.getId(),
        o.getId(),
        m.getRole(),
        o.getName(),
        u.getFullName()
      )
    );
  }

  @PostMapping("/logout")
  public ApiResponse<String> logout() {
    return ApiResponse.ok("logged out", "Logged out successfully");
  }
}
