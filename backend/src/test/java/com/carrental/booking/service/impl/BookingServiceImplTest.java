package com.carrental.booking.service.impl;

import com.carrental.booking.entity.Booking;
import com.carrental.booking.entity.BookingStatus;
import com.carrental.booking.entity.OperationType;
import com.carrental.booking.repository.BookingRepository;
import com.carrental.booking.service.BookingSecurityService;
import com.carrental.common.exception.ResourceNotFoundException;
import com.carrental.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingServiceImplTest {

    private BookingRepository bookingRepository;
    private BookingSecurityService bookingSecurityService;
    private BookingServiceImpl bookingService;

    @BeforeEach
    void setUp() {
        bookingRepository = mock(BookingRepository.class);
        bookingSecurityService = mock(BookingSecurityService.class);
        bookingService = new BookingServiceImpl(bookingRepository, bookingSecurityService);
    }

    @Test
    void should_createBookingSuccessfully_when_authorized() {
        UUID tenantId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Booking booking = Booking.builder()
                .tenantId(tenantId)
                .branchId(branchId)
                .bookingCode("CR-001")
                .pickupDate(LocalDate.now())
                .returnDate(LocalDate.now().plusDays(2))
                .build();

        UserPrincipal user = new UserPrincipal(userId, tenantId, 2, List.of(branchId), false);

        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Booking result = bookingService.createBooking(booking, user);

        assertNotNull(result);
        assertEquals(BookingStatus.HOLD, result.getStatus());
        assertNotNull(result.getHoldExpiresAt());
        assertEquals(userId, result.getCreatedBy());

        verify(bookingSecurityService).validateBookingOperation(booking, user, OperationType.CREATE);
        verify(bookingRepository).save(booking);
    }

    @Test
    void should_handoverVehicleSuccessfully_when_authorizedAndBookingExists() {
        UUID bookingId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Booking booking = Booking.builder()
                .id(bookingId)
                .tenantId(tenantId)
                .branchId(branchId)
                .bookingCode("CR-001")
                .status(BookingStatus.CONFIRMED)
                .build();

        UserPrincipal user = new UserPrincipal(userId, tenantId, 2, List.of(branchId), false);

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Booking result = bookingService.handoverVehicle(bookingId, user, 1000, "full", "Clean vehicle");

        assertNotNull(result);
        assertEquals(BookingStatus.HANDED_OVER, result.getStatus());
        assertEquals(userId, result.getHandoverBy());
        assertEquals(1000, result.getInitialKm());
        assertEquals("full", result.getInitialFuel());
        assertEquals("Clean vehicle", result.getNotes());

        verify(bookingSecurityService).validateBookingOperation(booking, user, OperationType.HANDOVER);
        verify(bookingRepository).save(booking);
    }

    @Test
    void should_throwResourceNotFoundException_when_handoverBookingDoesNotExist() {
        UUID bookingId = UUID.randomUUID();
        UserPrincipal user = new UserPrincipal(UUID.randomUUID(), UUID.randomUUID(), 2, List.of(), false);

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> bookingService.handoverVehicle(bookingId, user, 1000, "full", "notes"));

        verify(bookingRepository, never()).save(any());
        verifyNoInteractions(bookingSecurityService);
    }

    @Test
    void should_returnVehicleSuccessfully_when_authorizedAndBookingExists() {
        UUID bookingId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Booking booking = Booking.builder()
                .id(bookingId)
                .tenantId(tenantId)
                .branchId(branchId)
                .bookingCode("CR-001")
                .status(BookingStatus.HANDED_OVER)
                .notes("Clean vehicle")
                .build();

        UserPrincipal user = new UserPrincipal(userId, tenantId, 2, List.of(branchId), false);

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Booking result = bookingService.returnVehicle(bookingId, user, 1200, "half", "No scratches");

        assertNotNull(result);
        assertEquals(BookingStatus.RETURNED, result.getStatus());
        assertEquals(userId, result.getReturnedBy());
        assertEquals(1200, result.getFinalKm());
        assertEquals("half", result.getFinalFuel());
        assertEquals("Clean vehicle; No scratches", result.getNotes());

        verify(bookingSecurityService).validateBookingOperation(booking, user, OperationType.RETURN);
        verify(bookingRepository).save(booking);
    }

    @Test
    void should_throwResourceNotFoundException_when_returnBookingDoesNotExist() {
        UUID bookingId = UUID.randomUUID();
        UserPrincipal user = new UserPrincipal(UUID.randomUUID(), UUID.randomUUID(), 2, List.of(), false);

        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> bookingService.returnVehicle(bookingId, user, 1200, "half", "notes"));

        verify(bookingRepository, never()).save(any());
        verifyNoInteractions(bookingSecurityService);
    }
}
