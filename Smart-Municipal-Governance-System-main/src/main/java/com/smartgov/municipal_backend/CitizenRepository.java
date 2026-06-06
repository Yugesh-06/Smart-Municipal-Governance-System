package com.smartgov.municipal_backend;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CitizenRepository extends JpaRepository<Citizen, Long> {
    // Custom method to find a citizen by email for the LOGIN function
    Optional<Citizen> findByEmail(String email);
}
