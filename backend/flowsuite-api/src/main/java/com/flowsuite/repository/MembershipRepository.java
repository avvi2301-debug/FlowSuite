package com.flowsuite.repository;

import com.flowsuite.entity.Membership;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipRepository extends JpaRepository<Membership, Long> {
  Optional<Membership> findByUserIdAndOrganizationId(Long u, Long o);
  List<Membership> findByOrganizationId(Long o);
  long countByOrganizationId(Long o);
}
