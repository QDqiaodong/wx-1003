package com.example.app.service;

import com.example.app.dto.request.ShedRequest;
import com.example.app.dto.response.ShedDTO;
import com.example.app.entity.Building;
import com.example.app.entity.Shed;
import com.example.app.repository.BuildingRepository;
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
public class ShedService {
    
    private final ShedRepository shedRepository;
    private final BuildingRepository buildingRepository;
    
    @Transactional(readOnly = true)
    public List<ShedDTO> findAll() {
        return shedRepository.findAll().stream()
                .map(shed -> {
                    String buildingName = buildingRepository.findById(shed.getBuildingId())
                            .map(Building::getName).orElse("未知");
                    return ShedDTO.fromEntityWithBuilding(shed, buildingName);
                })
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ShedDTO> findByBuildingId(Long buildingId) {
        return shedRepository.findByBuildingId(buildingId).stream()
                .map(shed -> {
                    String buildingName = buildingRepository.findById(shed.getBuildingId())
                            .map(Building::getName).orElse("未知");
                    return ShedDTO.fromEntityWithBuilding(shed, buildingName);
                })
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ShedDTO> findActiveByBuildingId(Long buildingId) {
        return shedRepository.findByBuildingIdAndStatus(buildingId, 1).stream()
                .map(shed -> {
                    String buildingName = buildingRepository.findById(shed.getBuildingId())
                            .map(Building::getName).orElse("未知");
                    return ShedDTO.fromEntityWithBuilding(shed, buildingName);
                })
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public ShedDTO findById(Long id) {
        Shed shed = shedRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("停车棚不存在: " + id));
        String buildingName = buildingRepository.findById(shed.getBuildingId())
                .map(Building::getName).orElse("未知");
        return ShedDTO.fromEntityWithBuilding(shed, buildingName);
    }
    
    @Transactional
    public ShedDTO create(ShedRequest request) {
        buildingRepository.findById(request.getBuildingId())
                .orElseThrow(() -> new IllegalArgumentException("楼栋不存在: " + request.getBuildingId()));
        
        Shed shed = new Shed();
        shed.setName(request.getName());
        shed.setBuildingId(request.getBuildingId());
        shed.setStatus(1);
        Shed saved = shedRepository.save(shed);
        
        String buildingName = buildingRepository.findById(saved.getBuildingId())
                .map(Building::getName).orElse("未知");
        log.info("创建停车棚: {} - {}", buildingName, saved.getName());
        return ShedDTO.fromEntityWithBuilding(saved, buildingName);
    }
    
    @Transactional
    public ShedDTO update(Long id, ShedRequest request) {
        Shed shed = shedRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("停车棚不存在: " + id));
        
        buildingRepository.findById(request.getBuildingId())
                .orElseThrow(() -> new IllegalArgumentException("楼栋不存在: " + request.getBuildingId()));
        
        shed.setName(request.getName());
        shed.setBuildingId(request.getBuildingId());
        Shed updated = shedRepository.save(shed);
        
        String buildingName = buildingRepository.findById(updated.getBuildingId())
                .map(Building::getName).orElse("未知");
        log.info("更新停车棚: {} - {}", buildingName, updated.getName());
        return ShedDTO.fromEntityWithBuilding(updated, buildingName);
    }
    
    @Transactional
    public void delete(Long id) {
        Shed shed = shedRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("停车棚不存在: " + id));
        shed.setStatus(0);
        shedRepository.save(shed);
        log.info("停用停车棚: {}", shed.getName());
    }
    
    @Transactional
    public void activate(Long id) {
        Shed shed = shedRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("停车棚不存在: " + id));
        shed.setStatus(1);
        shedRepository.save(shed);
        log.info("启用停车棚: {}", shed.getName());
    }
}