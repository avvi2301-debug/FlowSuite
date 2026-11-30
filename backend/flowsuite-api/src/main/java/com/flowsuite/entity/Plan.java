package com.flowsuite.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "plans")
public class Plan {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true, nullable = false)
  private String name;

  @Column(nullable = false)
  private BigDecimal price;

  private int maxSeats;
  private int maxProjects;
  private int apiLimit;
  private boolean advancedAnalytics;

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public BigDecimal getPrice() {
    return price;
  }

  public void setPrice(BigDecimal price) {
    this.price = price;
  }

  public int getMaxSeats() {
    return maxSeats;
  }

  public void setMaxSeats(int maxSeats) {
    this.maxSeats = maxSeats;
  }

  public int getMaxProjects() {
    return maxProjects;
  }

  public void setMaxProjects(int maxProjects) {
    this.maxProjects = maxProjects;
  }

  public int getApiLimit() {
    return apiLimit;
  }

  public void setApiLimit(int apiLimit) {
    this.apiLimit = apiLimit;
  }

  public boolean isAdvancedAnalytics() {
    return advancedAnalytics;
  }

  public void setAdvancedAnalytics(boolean advancedAnalytics) {
    this.advancedAnalytics = advancedAnalytics;
  }
}
