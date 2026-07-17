package com.carrental.booking.converter;

import com.carrental.booking.entity.BookingStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookingStatusConverterTest {

    private final BookingStatusConverter converter = new BookingStatusConverter();

    @Test
    void should_convertToDatabaseColumnCorrectly_when_validBookingStatusProvided() {
        assertEquals(1, converter.convertToDatabaseColumn(BookingStatus.PENDING_HANDOVER));
        assertEquals(2, converter.convertToDatabaseColumn(BookingStatus.HANDED_OVER));
        assertEquals(3, converter.convertToDatabaseColumn(BookingStatus.RETURNED));
        assertEquals(4, converter.convertToDatabaseColumn(BookingStatus.CANCELLED));
        assertNull(converter.convertToDatabaseColumn(null));
    }

    @Test
    void should_convertToEntityAttributeCorrectly_when_validCodeProvided() {
        assertEquals(BookingStatus.PENDING_HANDOVER, converter.convertToEntityAttribute(1));
        assertEquals(BookingStatus.HANDED_OVER, converter.convertToEntityAttribute(2));
        assertEquals(BookingStatus.RETURNED, converter.convertToEntityAttribute(3));
        assertEquals(BookingStatus.CANCELLED, converter.convertToEntityAttribute(4));
        assertNull(converter.convertToEntityAttribute(null));
    }

    @Test
    void should_throwException_when_invalidCodeProvided() {
        assertThrows(IllegalArgumentException.class, () -> converter.convertToEntityAttribute(99));
    }
}
