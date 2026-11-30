package com.flowsuite.repository;

import com.flowsuite.entity.Task;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
  List<Task> findByOrganizationId(Long o);
  long countByOrganizationId(Long o);
  long countByOrganizationIdAndStatus(Long o, String s);
}
