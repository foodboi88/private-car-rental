package com.carrental.booking.entity;

public enum BookingStatus {
    HOLD(1),
    CONFIRMED(2),
    HANDED_OVER(3),
    RETURNED(4),
    CANCELLED(5);

    private final int code;

    BookingStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static BookingStatus fromCode(int code) {
        for (BookingStatus status : BookingStatus.values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown BookingStatus code: " + code);
    }
}
