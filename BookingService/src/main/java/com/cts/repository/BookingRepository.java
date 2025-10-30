package com.cts.repository;

import com.cts.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.cts.pojos.Mechanic;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Integer> {

	List<Booking> findByMechanicIdAndBookingId(Mechanic mechanic, Integer bookingId);

    @Query("SELECT b.feedback FROM Booking b WHERE b.mechanicId = :mechanicId AND b.feedback IS NOT NULL")
    List<String> findFeedbackByMechanicId(Integer mechanicId);

	List<Booking> findAllByCustomerId(int authId);
}
 