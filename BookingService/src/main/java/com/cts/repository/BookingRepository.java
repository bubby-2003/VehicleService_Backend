package com.cts.repository;

import com.cts.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Integer> {

//    @Query("SELECT b.feedback FROM Booking b WHERE b.centerId = :mechanicId AND b.feedback IS NOT NULL")
//    List<String> findFeedbackByMechanicId(Integer mechanicId); // You may want to rename this if it's not mechanic-related

    List<Booking> findAllByCustomerId(int authId);

	List<Booking> findAllBookingByCenterId(int centerId);
}
