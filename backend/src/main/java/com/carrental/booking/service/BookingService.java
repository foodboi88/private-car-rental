package com.carrental.booking.service;

import com.carrental.booking.entity.Booking;
import com.carrental.security.UserPrincipal;

import java.util.UUID;

public interface BookingService {
    Booking createBooking(Booking booking, UserPrincipal currentUser);
    Booking handoverVehicle(UUID bookingId, UserPrincipal currentUser, Integer initialKm, String fuelLevel, String notes);
    Booking returnVehicle(UUID bookingId, UserPrincipal currentUser, Integer finalKm, String fuelLevel, String notes);
}
