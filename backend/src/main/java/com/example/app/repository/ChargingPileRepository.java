package com.example.app.repository;

import com.example.app.entity.ChargingPile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChargingPileRepository extends JpaRepository<ChargingPile, Long> {
    List<ChargingPile> findByBuildingId(Long buildingId);
    List<ChargingPile> findByShedId(Long shedId);
    List<ChargingPile> findByBuildingIdAndStatus(Long buildingId, Integer status);
    List<ChargingPile> findByStatus(Integer status);
    Optional<ChargingPile> findByDeviceNo(String deviceNo);
    boolean existsByDeviceNo(String deviceNo);
}