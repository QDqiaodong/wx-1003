package com.example.app.repository;

import com.example.app.entity.Building;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BuildingRepository extends JpaRepository<Building, Long> {
    List<Building> findByStatus(Integer status);
    Optional<Building> findByName(String name);
    boolean existsByName(String name);
}