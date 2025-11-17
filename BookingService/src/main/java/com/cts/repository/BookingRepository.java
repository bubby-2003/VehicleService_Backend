package com.cts.repository;

import com.cts.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Integer> {


    List<Booking> findAllByCustomerId(int authId);

	List<Booking> findAllBookingByCenterId(int centerId);
}
