package com.cts.repository;

import com.cts.entity.Vehicles;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicles, Integer> {
    List<Vehicles> findByCustomerId(int customerId);
}
