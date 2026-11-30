package com.flowsuite.repository;

import com.flowsuite.entity.Subscription;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository
  extends JpaRepository<Subscription, Long>
{
  Optional<Subscription> findByOrganizationId(Long o);
}
