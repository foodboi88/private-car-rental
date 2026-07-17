package com.carrental.booking.service;

import com.carrental.booking.entity.Booking;
import com.carrental.booking.entity.OperationType;
import com.carrental.security.UserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class BookingSecurityService {

    public void validateBookingOperation(Booking booking, UserPrincipal currentUser, OperationType opType) {
        if (booking == null || currentUser == null || opType == null) {
            throw new IllegalArgumentException("Booking, currentUser, and opType must not be null");
        }

        if (currentUser.isSuperAdmin()) {
            return; // Bypass all checks for super admin
        }

        UUID userTenantId = currentUser.getTenantId();
        if (userTenantId == null || !userTenantId.equals(booking.getTenantId())) {
            throw new AccessDeniedException("Tenant mismatch.");
        }

        int role = currentUser.getRole(); // 1: TENANT_ADMIN, 2: STAFF, 3: SALE

        // 1. Check Role Restrictions for Handover/Return
        if (role == 3 && (opType == OperationType.HANDOVER || opType == OperationType.RETURN)) {
            throw new AccessDeniedException("Sales agents are not authorized to perform handovers or returns.");
        }

        // 2. Check Branch Restrictions
        if (role != 1) {
            List<UUID> assignedBranches = currentUser.getBranchIds();
            if (assignedBranches == null || !assignedBranches.contains(booking.getBranchId())) {
                throw new AccessDeniedException("Operation restricted to assigned branches only.");
            }
        }
    }
}
