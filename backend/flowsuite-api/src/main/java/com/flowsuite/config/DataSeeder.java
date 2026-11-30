package com.flowsuite.config;

import com.flowsuite.entity.Plan;
import com.flowsuite.repository.PlanRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

  @Bean
  CommandLineRunner seedPlans(PlanRepository plans) {
    return args -> {
      if (plans.count() == 0) {
        Plan free = plan("FREE", 0, 3, 2, 1000, false);
        Plan starter = plan("STARTER", 499, 10, 20, 10000, false);
        Plan pro = plan("PROFESSIONAL", 999, 50, 100000, 100000, true);
        plans.save(free);
        plans.save(starter);
        plans.save(pro);
      }
    };
  }

  private Plan plan(
    String name,
    int rupees,
    int seats,
    int projects,
    int api,
    boolean analytics
  ) {
    Plan p = new Plan();
    p.setName(name);
    p.setPrice(BigDecimal.valueOf(rupees));
    p.setMaxSeats(seats);
    p.setMaxProjects(projects);
    p.setApiLimit(api);
    p.setAdvancedAnalytics(analytics);
    return p;
  }
}
