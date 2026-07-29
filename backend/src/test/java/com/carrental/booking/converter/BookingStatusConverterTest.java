package com.carrental.booking.converter;

import com.carrental.booking.entity.BookingStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookingStatusConverterTest {

    private final BookingStatusConverter converter = new BookingStatusConverter();

    @Test
    void should_convertToDatabaseColumnCorrectly_when_validBookingStatusProvided() {
        assertEquals(1, converter.convertToDatabaseColumn(BookingStatus.HOLD));
        assertEquals(2, converter.convertToDatabaseColumn(BookingStatus.CONFIRMED));
        assertEquals(3, converter.convertToDatabaseColumn(BookingStatus.HANDED_OVER));
        assertEquals(4, converter.convertToDatabaseColumn(BookingStatus.RETURNED));
        assertEquals(5, converter.convertToDatabaseColumn(BookingStatus.CANCELLED));
        assertNull(converter.convertToDatabaseColumn(null));
    }

    @Test
    void should_convertToEntityAttributeCorrectly_when_validCodeProvided() {
        assertEquals(BookingStatus.HOLD, converter.convertToEntityAttribute(1));
        assertEquals(BookingStatus.CONFIRMED, converter.convertToEntityAttribute(2));
        assertEquals(BookingStatus.HANDED_OVER, converter.convertToEntityAttribute(3));
        assertEquals(BookingStatus.RETURNED, converter.convertToEntityAttribute(4));
        assertEquals(BookingStatus.CANCELLED, converter.convertToEntityAttribute(5));
        assertNull(converter.convertToEntityAttribute(null));
    }

    @Test
    void should_throwException_when_invalidCodeProvided() {
        assertThrows(IllegalArgumentException.class, () -> converter.convertToEntityAttribute(99));
    }
}
