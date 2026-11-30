package com.flowsuite.repository;

import com.flowsuite.entity.Customer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
  List<Customer> findByOrganizationId(Long o);
  long countByOrganizationId(Long o);
}
