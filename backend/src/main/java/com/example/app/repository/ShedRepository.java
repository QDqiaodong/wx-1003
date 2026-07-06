package com.example.app.repository;

import com.example.app.entity.Shed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShedRepository extends JpaRepository<Shed, Long> {
    List<Shed> findByBuildingId(Long buildingId);
    List<Shed> findByBuildingIdAndStatus(Long buildingId, Integer status);
    List<Shed> findByStatus(Integer status);
}