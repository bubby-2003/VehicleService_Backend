package com.cts.dto;

import com.cts.entity.Booking.VerificationStatus;
import lombok.Data;

@Data
public class BookingVerificationUpdateDTO {
    private VerificationStatus isVerified; // YES, NO, or REJECTED
}
