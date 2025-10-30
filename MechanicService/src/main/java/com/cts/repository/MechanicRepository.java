package com.cts.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cts.entity.Mechanic;

public interface MechanicRepository extends JpaRepository<Mechanic, Integer>{
	

	Optional<Mechanic> findByAuthId(int id);
}
