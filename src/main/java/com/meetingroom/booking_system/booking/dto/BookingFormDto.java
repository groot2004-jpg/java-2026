package com.meetingroom.booking_system.booking.dto;

/**
 * DTO для формы создания бронирования.
 * Используется контроллером и шаблоном bookings/create.html.
 */
public class BookingFormDto {

    private Long roomId;
    private String startTime;
    private String endTime;
    private String note;

    public BookingFormDto() {
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
