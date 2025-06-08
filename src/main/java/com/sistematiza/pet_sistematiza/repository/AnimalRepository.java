package com.sistematiza.pet_sistematiza.repository;

import com.sistematiza.pet_sistematiza.model.Animal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnimalRepository extends JpaRepository<Animal, Long> {
}