package com.flowsuite.service;

import com.flowsuite.entity.*;
import com.flowsuite.multitenancy.TenantContext;
import com.flowsuite.repository.*;
import org.springframework.stereotype.Service;

@Service
public class TenantService {

  public <T extends Object> T tenantEntity(T entity) {
    return entity;
  }

  public Long organizationId() {
    Long id = TenantContext.get();
    if (id == null) throw new IllegalStateException(
      "Organization context is missing"
    );
    return id;
  }

  public void verifyProject(ProjectRepository repo, Long id) {
    Project p = repo
      .findById(id)
      .orElseThrow(() -> new IllegalArgumentException("Project not found"));
    if (
      !p.getOrganization().getId().equals(organizationId())
    ) throw new SecurityException("Forbidden tenant resource");
  }

  public void verifyTask(TaskRepository repo, Long id) {
    Task t = repo
      .findById(id)
      .orElseThrow(() -> new IllegalArgumentException("Task not found"));
    if (
      !t.getOrganization().getId().equals(organizationId())
    ) throw new SecurityException("Forbidden tenant resource");
  }

  public void verifyCustomer(CustomerRepository repo, Long id) {
    Customer c = repo
      .findById(id)
      .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
    if (
      !c.getOrganization().getId().equals(organizationId())
    ) throw new SecurityException("Forbidden tenant resource");
  }
}
