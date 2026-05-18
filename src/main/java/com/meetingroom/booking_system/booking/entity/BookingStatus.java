package com.meetingroom.booking_system.booking.entity;

public enum BookingStatus {
    PENDING, CONFIRMED, CANCELLED,
    /** @deprecated use CONFIRMED instead */
    @Deprecated
    ACTIVE
}
