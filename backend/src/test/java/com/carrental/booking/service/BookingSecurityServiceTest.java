package com.carrental.booking.service;

import com.carrental.booking.entity.Booking;
import com.carrental.booking.entity.OperationType;
import com.carrental.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BookingSecurityServiceTest {

    private final BookingSecurityService securityService = new BookingSecurityService();

    @Test
    void should_permitOperation_when_userIsSuperAdmin() {
        UUID tenantId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();

        Booking booking = Booking.builder()
                .tenantId(tenantId)
                .branchId(branchId)
                .build();

        UserPrincipal superAdmin = new UserPrincipal(UUID.randomUUID(), null, 0, List.of(), true);

        // Should not throw any exception
        assertDoesNotThrow(() -> securityService.validateBookingOperation(booking, superAdmin, OperationType.CREATE));
        assertDoesNotThrow(() -> securityService.validateBookingOperation(booking, superAdmin, OperationType.HANDOVER));
        assertDoesNotThrow(() -> securityService.validateBookingOperation(booking, superAdmin, OperationType.RETURN));
    }

    @Test
    void should_throwAccessDeniedException_when_tenantMismatch() {
        UUID tenantA = UUID.randomUUID();
        UUID tenantB = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();

        Booking booking = Booking.builder()
                .tenantId(tenantA)
                .branchId(branchId)
                .build();

        UserPrincipal user = new UserPrincipal(UUID.randomUUID(), tenantB, 2, List.of(branchId), false);

        AccessDeniedException ex = assertThrows(AccessDeniedException.class,
                () -> securityService.validateBookingOperation(booking, user, OperationType.CREATE));
        assertEquals("Tenant mismatch.", ex.getMessage());
    }

    @Test
    void should_permitOperation_when_tenantAdminRequests() {
        UUID tenantId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();

        Booking booking = Booking.builder()
                .tenantId(tenantId)
                .branchId(branchId)
                .build();

        UserPrincipal tenantAdmin = new UserPrincipal(UUID.randomUUID(), tenantId, 1, List.of(), false);

        assertDoesNotThrow(() -> securityService.validateBookingOperation(booking, tenantAdmin, OperationType.CREATE));
        assertDoesNotThrow(() -> securityService.validateBookingOperation(booking, tenantAdmin, OperationType.HANDOVER));
        assertDoesNotThrow(() -> securityService.validateBookingOperation(booking, tenantAdmin, OperationType.RETURN));
    }

    @Test
    void should_throwAccessDeniedException_when_saleAgentAttemptsHandoverOrReturn() {
        UUID tenantId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();

        Booking booking = Booking.builder()
                .tenantId(tenantId)
                .branchId(branchId)
                .build();

        UserPrincipal saleAgent = new UserPrincipal(UUID.randomUUID(), tenantId, 3, List.of(branchId), false);

        AccessDeniedException handoverEx = assertThrows(AccessDeniedException.class,
                () -> securityService.validateBookingOperation(booking, saleAgent, OperationType.HANDOVER));
        assertEquals("Sales agents are not authorized to perform handovers or returns.", handoverEx.getMessage());

        AccessDeniedException returnEx = assertThrows(AccessDeniedException.class,
                () -> securityService.validateBookingOperation(booking, saleAgent, OperationType.RETURN));
        assertEquals("Sales agents are not authorized to perform handovers or returns.", returnEx.getMessage());
    }

    @Test
    void should_permitOperation_when_saleAgentAttemptsCreateInAssignedBranch() {
        UUID tenantId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();

        Booking booking = Booking.builder()
                .tenantId(tenantId)
                .branchId(branchId)
                .build();

        UserPrincipal saleAgent = new UserPrincipal(UUID.randomUUID(), tenantId, 3, List.of(branchId), false);

        assertDoesNotThrow(() -> securityService.validateBookingOperation(booking, saleAgent, OperationType.CREATE));
    }

    @Test
    void should_throwAccessDeniedException_when_nonAdminAccessesUnassignedBranch() {
        UUID tenantId = UUID.randomUUID();
        UUID branchId1 = UUID.randomUUID();
        UUID branchId2 = UUID.randomUUID();

        Booking booking = Booking.builder()
                .tenantId(tenantId)
                .branchId(branchId1)
                .build();

        UserPrincipal staff = new UserPrincipal(UUID.randomUUID(), tenantId, 2, List.of(branchId2), false);

        AccessDeniedException ex = assertThrows(AccessDeniedException.class,
                () -> securityService.validateBookingOperation(booking, staff, OperationType.CREATE));
        assertEquals("Operation restricted to assigned branches only.", ex.getMessage());
    }

    @Test
    void should_permitOperation_when_staffAccessesAssignedBranch() {
        UUID tenantId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();

        Booking booking = Booking.builder()
                .tenantId(tenantId)
                .branchId(branchId)
                .build();

        UserPrincipal staff = new UserPrincipal(UUID.randomUUID(), tenantId, 2, List.of(branchId), false);

        assertDoesNotThrow(() -> securityService.validateBookingOperation(booking, staff, OperationType.CREATE));
        assertDoesNotThrow(() -> securityService.validateBookingOperation(booking, staff, OperationType.HANDOVER));
        assertDoesNotThrow(() -> securityService.validateBookingOperation(booking, staff, OperationType.RETURN));
    }
}
