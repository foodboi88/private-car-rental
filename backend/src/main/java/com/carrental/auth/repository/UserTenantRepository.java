package com.carrental.auth.repository;

import com.carrental.auth.entity.UserTenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface UserTenantRepository extends JpaRepository<UserTenant, UserTenant.UserTenantId> {
    List<UserTenant> findAllByUserId(UUID userId);
    List<UserTenant> findAllByTenantId(UUID tenantId);
}
