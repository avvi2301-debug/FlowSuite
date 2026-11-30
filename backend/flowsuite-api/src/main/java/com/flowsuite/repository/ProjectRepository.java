package com.flowsuite.repository;

import com.flowsuite.entity.Project;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {
  List<Project> findByOrganizationId(Long o);
  long countByOrganizationId(Long o);
}
