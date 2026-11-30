package com.flowsuite.repository;

import com.flowsuite.entity.AuditLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
  List<AuditLog> findByOrganizationIdOrderByTimestampDesc(Long o);
}
