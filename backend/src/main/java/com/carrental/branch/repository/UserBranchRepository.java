package com.carrental.branch.repository;

import com.carrental.branch.entity.UserBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface UserBranchRepository extends JpaRepository<UserBranch, UserBranch.UserBranchId> {
    List<UserBranch> findAllByUserIdAndTenantId(UUID userId, UUID tenantId);
    List<UserBranch> findAllByTenantId(UUID tenantId);
    void deleteAllByUserIdAndTenantId(UUID userId, UUID tenantId);
}
