package com.carrental.branch.repository;

import com.carrental.branch.entity.Branch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BranchRepository extends JpaRepository<Branch, UUID> {

    List<Branch> findAllByTenantId(UUID tenantId);

    long countByTenantIdAndIsDeletedFalse(UUID tenantId);

    boolean existsByTenantIdAndCodeAndIsDeletedFalse(UUID tenantId, String code);

    boolean existsByTenantIdAndCodeAndIdNotAndIsDeletedFalse(UUID tenantId, String code, UUID id);

    Optional<Branch> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    @Query("SELECT b FROM Branch b WHERE b.tenantId = :tenantId AND b.isDeleted = false " +
           "AND (:status IS NULL OR b.status = :status) " +
           "AND (:search IS NULL OR LOWER(b.name) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(b.code) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(b.phone) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Branch> searchBranches(@Param("tenantId") UUID tenantId,
                               @Param("search") String search,
                               @Param("status") String status,
                               Pageable pageable);
}
