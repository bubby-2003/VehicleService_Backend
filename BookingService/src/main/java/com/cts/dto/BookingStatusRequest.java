package com.cts.dto;

import com.cts.entity.Booking.Status;

import lombok.Data;

@Data
public class BookingStatusRequest {
    private Status status; // COMPLETED PENDING UPCOMING
}
