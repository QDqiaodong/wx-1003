package com.example.app.service;

import com.example.app.dto.request.BuildingRequest;
import com.example.app.dto.response.BuildingDTO;
import com.example.app.dto.response.BuildingWithShedsDTO;
import com.example.app.entity.Building;
import com.example.app.repository.BuildingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BuildingService {
    
    private final BuildingRepository buildingRepository;
    
    @Transactional(readOnly = true)
    public List<BuildingDTO> findAll() {
        return buildingRepository.findAll().stream()
                .map(BuildingDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BuildingDTO> findActive() {
        return buildingRepository.findByStatus(1).stream()
                .map(BuildingDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public BuildingDTO findById(Long id) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("楼栋不存在: " + id));
        return BuildingDTO.fromEntity(building);
    }
    
    @Transactional
    public BuildingDTO create(BuildingRequest request) {
        if (buildingRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("楼栋名称已存在: " + request.getName());
        }
        Building building = new Building();
        building.setName(request.getName());
        building.setStatus(1);
        Building saved = buildingRepository.save(building);
        log.info("创建楼栋: {}", saved.getName());
        return BuildingDTO.fromEntity(saved);
    }
    
    @Transactional
    public BuildingDTO update(Long id, BuildingRequest request) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("楼栋不存在: " + id));
        
        if (!building.getName().equals(request.getName()) && buildingRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("楼栋名称已存在: " + request.getName());
        }
        
        building.setName(request.getName());
        Building updated = buildingRepository.save(building);
        log.info("更新楼栋: {}", updated.getName());
        return BuildingDTO.fromEntity(updated);
    }
    
    @Transactional
    public void delete(Long id) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("楼栋不存在: " + id));
        building.setStatus(0);
        buildingRepository.save(building);
        log.info("停用楼栋: {}", building.getName());
    }
    
    @Transactional
    public void activate(Long id) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("楼栋不存在: " + id));
        building.setStatus(1);
        buildingRepository.save(building);
        log.info("启用楼栋: {}", building.getName());
    }
}