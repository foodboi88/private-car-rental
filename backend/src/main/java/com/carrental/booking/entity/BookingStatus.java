package com.carrental.booking.entity;

public enum BookingStatus {
    PENDING_HANDOVER(1),
    HANDED_OVER(2),
    RETURNED(3),
    CANCELLED(4);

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
