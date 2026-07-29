package com.carrental.booking.service.impl;

import com.carrental.booking.entity.Booking;
import com.carrental.booking.entity.BookingStatus;
import com.carrental.booking.entity.OperationType;
import com.carrental.booking.repository.BookingRepository;
import com.carrental.booking.service.BookingSecurityService;
import com.carrental.booking.service.BookingService;
import com.carrental.common.exception.ResourceNotFoundException;
import com.carrental.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final BookingSecurityService bookingSecurityService;

    public BookingServiceImpl(BookingRepository bookingRepository, BookingSecurityService bookingSecurityService) {
        this.bookingRepository = bookingRepository;
        this.bookingSecurityService = bookingSecurityService;
    }

    @Override
    public Booking createBooking(Booking booking, UserPrincipal currentUser) {
        bookingSecurityService.validateBookingOperation(booking, currentUser, OperationType.CREATE);
        booking.setStatus(BookingStatus.HOLD);
        booking.setHoldExpiresAt(OffsetDateTime.now().plusMinutes(15));
        booking.setCreatedBy(currentUser.getUserId());
        return bookingRepository.save(booking);
    }

    @Override
    public Booking handoverVehicle(UUID bookingId, UserPrincipal currentUser, Integer initialKm, String fuelLevel, String notes) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));

        bookingSecurityService.validateBookingOperation(booking, currentUser, OperationType.HANDOVER);

        booking.setStatus(BookingStatus.HANDED_OVER);
        booking.setHandoverBy(currentUser.getUserId());
        booking.setInitialKm(initialKm);
        booking.setInitialFuel(fuelLevel);
        if (notes != null) {
            booking.setNotes(booking.getNotes() != null ? booking.getNotes() + "; " + notes : notes);
        }

        return bookingRepository.save(booking);
    }

    @Override
    public Booking returnVehicle(UUID bookingId, UserPrincipal currentUser, Integer finalKm, String fuelLevel, String notes) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));

        bookingSecurityService.validateBookingOperation(booking, currentUser, OperationType.RETURN);

        booking.setStatus(BookingStatus.RETURNED);
        booking.setReturnedBy(currentUser.getUserId());
        booking.setFinalKm(finalKm);
        booking.setFinalFuel(fuelLevel);
        if (notes != null) {
            booking.setNotes(booking.getNotes() != null ? booking.getNotes() + "; " + notes : notes);
        }

        return bookingRepository.save(booking);
    }
}
