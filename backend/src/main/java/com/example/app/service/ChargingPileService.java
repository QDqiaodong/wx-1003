package com.example.app.service;

import com.example.app.dto.request.ChargingPileRequest;
import com.example.app.dto.response.ChargingPileDTO;
import com.example.app.entity.Building;
import com.example.app.entity.ChargingPile;
import com.example.app.entity.Shed;
import com.example.app.repository.BuildingRepository;
import com.example.app.repository.ChargingPileRepository;
import com.example.app.repository.ShedRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChargingPileService {
    
    private final ChargingPileRepository chargingPileRepository;
    private final BuildingRepository buildingRepository;
    private final ShedRepository shedRepository;
    
    @Transactional(readOnly = true)
    public List<ChargingPileDTO> findAll() {
        return chargingPileRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ChargingPileDTO> findByBuildingId(Long buildingId) {
        return chargingPileRepository.findByBuildingId(buildingId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ChargingPileDTO> findByShedId(Long shedId) {
        return chargingPileRepository.findByShedId(shedId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public ChargingPileDTO findById(Long id) {
        ChargingPile pile = chargingPileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("充电桩不存在: " + id));
        return convertToDTO(pile);
    }
    
    @Transactional
    public ChargingPileDTO create(ChargingPileRequest request) {
        validateBuildingAndShed(request.getBuildingId(), request.getShedId());
        
        if (chargingPileRepository.existsByDeviceNo(request.getDeviceNo())) {
            throw new IllegalArgumentException("设备编号已存在: " + request.getDeviceNo());
        }
        
        ChargingPile pile = new ChargingPile();
        pile.setDeviceNo(request.getDeviceNo());
        pile.setRatedPower(request.getRatedPower());
        pile.setInstallationLocation(request.getInstallationLocation());
        pile.setBuildingId(request.getBuildingId());
        pile.setShedId(request.getShedId());
        pile.setStatus(1);
        
        ChargingPile saved = chargingPileRepository.save(pile);
        log.info("创建充电桩: {}", saved.getDeviceNo());
        return convertToDTO(saved);
    }
    
    @Transactional
    public ChargingPileDTO update(Long id, ChargingPileRequest request) {
        ChargingPile pile = chargingPileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("充电桩不存在: " + id));
        
        validateBuildingAndShed(request.getBuildingId(), request.getShedId());
        
        if (!pile.getDeviceNo().equals(request.getDeviceNo()) 
                && chargingPileRepository.existsByDeviceNo(request.getDeviceNo())) {
            throw new IllegalArgumentException("设备编号已存在: " + request.getDeviceNo());
        }
        
        pile.setDeviceNo(request.getDeviceNo());
        pile.setRatedPower(request.getRatedPower());
        pile.setInstallationLocation(request.getInstallationLocation());
        pile.setBuildingId(request.getBuildingId());
        pile.setShedId(request.getShedId());
        
        ChargingPile updated = chargingPileRepository.save(pile);
        log.info("更新充电桩: {}", updated.getDeviceNo());
        return convertToDTO(updated);
    }
    
    @Transactional
    public void delete(Long id) {
        ChargingPile pile = chargingPileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("充电桩不存在: " + id));
        pile.setStatus(0);
        chargingPileRepository.save(pile);
        log.info("停用充电桩: {}", pile.getDeviceNo());
    }
    
    @Transactional
    public void activate(Long id) {
        ChargingPile pile = chargingPileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("充电桩不存在: " + id));
        pile.setStatus(1);
        chargingPileRepository.save(pile);
        log.info("启用充电桩: {}", pile.getDeviceNo());
    }
    
    private void validateBuildingAndShed(Long buildingId, Long shedId) {
        Building building = buildingRepository.findById(buildingId)
                .orElseThrow(() -> new IllegalArgumentException("楼栋不存在: " + buildingId));
        
        Shed shed = shedRepository.findById(shedId)
                .orElseThrow(() -> new IllegalArgumentException("停车棚不存在: " + shedId));
        
        if (!shed.getBuildingId().equals(buildingId)) {
            throw new IllegalArgumentException("停车棚不属于指定楼栋");
        }
    }
    
    private ChargingPileDTO convertToDTO(ChargingPile pile) {
        String buildingName = buildingRepository.findById(pile.getBuildingId())
                .map(Building::getName).orElse("未知");
        String shedName = shedRepository.findById(pile.getShedId())
                .map(Shed::getName).orElse("未知");
        return ChargingPileDTO.fromEntityWithNames(pile, buildingName, shedName);
    }
}