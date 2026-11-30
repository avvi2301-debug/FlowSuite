package com.flowsuite.controller;

import com.flowsuite.dto.Dtos.ApiResponse;
import com.flowsuite.dto.Dtos.CustomerRequest;
import com.flowsuite.dto.Dtos.ProjectRequest;
import com.flowsuite.dto.Dtos.TaskRequest;
import com.flowsuite.entity.Customer;
import com.flowsuite.entity.Membership;
import com.flowsuite.entity.Organization;
import com.flowsuite.entity.Project;
import com.flowsuite.entity.Subscription;
import com.flowsuite.entity.Task;
import com.flowsuite.entity.User;
import com.flowsuite.repository.CustomerRepository;
import com.flowsuite.repository.MembershipRepository;
import com.flowsuite.repository.OrganizationRepository;
import com.flowsuite.repository.ProjectRepository;
import com.flowsuite.repository.SubscriptionRepository;
import com.flowsuite.repository.TaskRepository;
import com.flowsuite.repository.UserRepository;
import com.flowsuite.service.TenantService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ModuleController {

  private final OrganizationRepository organizations;
  private final ProjectRepository projects;
  private final TaskRepository tasks;
  private final CustomerRepository customers;
  private final UserRepository users;
  private final MembershipRepository memberships;
  private final SubscriptionRepository subscriptions;
  private final TenantService tenant;

  public ModuleController(
    OrganizationRepository organizations,
    ProjectRepository projects,
    TaskRepository tasks,
    CustomerRepository customers,
    UserRepository users,
    MembershipRepository memberships,
    SubscriptionRepository subscriptions,
    TenantService tenant
  ) {
    this.organizations = organizations;
    this.projects = projects;
    this.tasks = tasks;
    this.customers = customers;
    this.users = users;
    this.memberships = memberships;
    this.subscriptions = subscriptions;
    this.tenant = tenant;
  }

  private Organization currentOrganization() {
    return organizations
      .findById(tenant.organizationId())
      .orElseThrow(() ->
        new IllegalArgumentException("Organization not found")
      );
  }

  @GetMapping("/projects")
  public ApiResponse<List<Project>> projectList() {
    return ApiResponse.ok(
      projects.findByOrganizationId(tenant.organizationId())
    );
  }

  @PostMapping("/projects")
  public ApiResponse<Project> projectCreate(
    @Valid @RequestBody ProjectRequest request
  ) {
    Subscription subscription = subscriptions
      .findByOrganizationId(tenant.organizationId())
      .orElseThrow(() ->
        new IllegalArgumentException("Subscription not found")
      );

    int maxProjects = subscription.getPlan().getMaxProjects();
    if (
      maxProjects > 0 &&
      projects.countByOrganizationId(tenant.organizationId()) >= maxProjects
    ) {
      throw new IllegalArgumentException(
        "Project limit reached. Upgrade your plan to create more projects."
      );
    }

    Project project = new Project();
    project.setOrganization(currentOrganization());
    applyProject(project, request);
    projects.save(project);
    return ApiResponse.ok(project, "Project created");
  }

  @PutMapping("/projects/{id}")
  public ApiResponse<Project> projectUpdate(
    @PathVariable Long id,
    @Valid @RequestBody ProjectRequest request
  ) {
    tenant.verifyProject(projects, id);
    Project project = projects.findById(id).orElseThrow();
    applyProject(project, request);
    projects.save(project);
    return ApiResponse.ok(project, "Project updated");
  }

  @DeleteMapping("/projects/{id}")
  public ApiResponse<String> projectDelete(@PathVariable Long id) {
    tenant.verifyProject(projects, id);
    projects.deleteById(id);
    return ApiResponse.ok("deleted", "Project deleted");
  }

  private void applyProject(Project project, ProjectRequest request) {
    project.setName(request.name());
    project.setDescription(request.description());
    if (request.startDate() != null && !request.startDate().isBlank()) {
      project.setStartDate(LocalDate.parse(request.startDate()));
    }
    if (request.dueDate() != null && !request.dueDate().isBlank()) {
      project.setDueDate(LocalDate.parse(request.dueDate()));
    }
    if (request.status() != null) {
      project.setStatus(request.status());
    }
    if (request.priority() != null) {
      project.setPriority(request.priority());
    }
    if (request.progress() != null) {
      project.setProgress(request.progress());
    }
  }

  @GetMapping("/tasks")
  public ApiResponse<List<Task>> taskList() {
    return ApiResponse.ok(tasks.findByOrganizationId(tenant.organizationId()));
  }

  @PostMapping("/tasks")
  public ApiResponse<Task> taskCreate(@Valid @RequestBody TaskRequest request) {
    tenant.verifyProject(projects, request.projectId());

    Task task = new Task();
    task.setOrganization(currentOrganization());
    task.setProject(projects.findById(request.projectId()).orElseThrow());
    task.setTitle(request.title());
    task.setDescription(request.description());
    applyTaskFields(task, request);
    tasks.save(task);
    return ApiResponse.ok(task, "Task created");
  }

  @PutMapping("/tasks/{id}")
  public ApiResponse<Task> taskUpdate(
    @PathVariable Long id,
    @Valid @RequestBody TaskRequest request
  ) {
    tenant.verifyTask(tasks, id);
    tenant.verifyProject(projects, request.projectId());

    Task task = tasks.findById(id).orElseThrow();
    task.setProject(projects.findById(request.projectId()).orElseThrow());
    task.setTitle(request.title());
    task.setDescription(request.description());
    applyTaskFields(task, request);
    tasks.save(task);
    return ApiResponse.ok(task, "Task updated");
  }

  private void applyTaskFields(Task task, TaskRequest request) {
    if (request.assigneeId() != null) {
      User assignee = users
        .findById(request.assigneeId())
        .orElseThrow(() -> new IllegalArgumentException("Assignee not found"));
      boolean belongsToOrganization = memberships
        .findByOrganizationId(tenant.organizationId())
        .stream()
        .anyMatch(membership ->
          membership.getUser().getId().equals(assignee.getId())
        );
      if (!belongsToOrganization) {
        throw new SecurityException("Forbidden tenant resource");
      }
      task.setAssignee(assignee);
    }
    if (request.priority() != null) {
      task.setPriority(request.priority());
    }
    if (request.status() != null) {
      task.setStatus(request.status());
    }
    if (request.startDate() != null && !request.startDate().isBlank()) {
      task.setStartDate(LocalDate.parse(request.startDate()));
    }
    if (request.dueDate() != null && !request.dueDate().isBlank()) {
      task.setDueDate(LocalDate.parse(request.dueDate()));
    }
  }

  @DeleteMapping("/tasks/{id}")
  public ApiResponse<String> taskDelete(@PathVariable Long id) {
    tenant.verifyTask(tasks, id);
    tasks.deleteById(id);
    return ApiResponse.ok("deleted", "Task deleted");
  }

  @GetMapping("/customers")
  public ApiResponse<List<Customer>> customerList() {
    return ApiResponse.ok(
      customers.findByOrganizationId(tenant.organizationId())
    );
  }

  @PostMapping("/customers")
  public ApiResponse<Customer> customerCreate(
    @Valid @RequestBody CustomerRequest request
  ) {
    Customer customer = new Customer();
    customer.setOrganization(currentOrganization());
    applyCustomer(customer, request);
    customers.save(customer);
    return ApiResponse.ok(customer, "Customer created");
  }

  @PutMapping("/customers/{id}")
  public ApiResponse<Customer> customerUpdate(
    @PathVariable Long id,
    @Valid @RequestBody CustomerRequest request
  ) {
    tenant.verifyCustomer(customers, id);
    Customer customer = customers.findById(id).orElseThrow();
    applyCustomer(customer, request);
    customers.save(customer);
    return ApiResponse.ok(customer, "Customer updated");
  }

  @DeleteMapping("/customers/{id}")
  public ApiResponse<String> customerDelete(@PathVariable Long id) {
    tenant.verifyCustomer(customers, id);
    customers.deleteById(id);
    return ApiResponse.ok("deleted", "Customer deleted");
  }

  private void applyCustomer(Customer customer, CustomerRequest request) {
    customer.setName(request.name());
    customer.setCompanyName(request.companyName());
    customer.setEmail(request.email());
    customer.setPhone(request.phone());
    customer.setAddress(request.address());
    customer.setNotes(request.notes());
  }

  @GetMapping("/employees")
  public ApiResponse<List<Map<String, Object>>> employees() {
    List<Map<String, Object>> output = new ArrayList<>();
    for (Membership membership : memberships.findByOrganizationId(
      tenant.organizationId()
    )) {
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("id", membership.getUser().getId());
      row.put("fullName", membership.getUser().getFullName());
      row.put("email", membership.getUser().getEmail());
      row.put("role", membership.getRole());
      row.put("status", membership.getUser().getStatus());
      output.add(row);
    }
    return ApiResponse.ok(output);
  }

  @GetMapping("/organization")
  public ApiResponse<Organization> organization() {
    return ApiResponse.ok(currentOrganization());
  }

  @PutMapping("/organization")
  public ApiResponse<Organization> organizationUpdate(
    @RequestBody Map<String, String> body
  ) {
    Organization organization = currentOrganization();
    if (body.get("name") != null && !body.get("name").isBlank()) {
      organization.setName(body.get("name").trim());
    }
    organizations.save(organization);
    return ApiResponse.ok(organization, "Organization updated");
  }
}
