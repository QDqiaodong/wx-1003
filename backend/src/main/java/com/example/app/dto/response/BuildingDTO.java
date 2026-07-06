package com.example.app.dto.response;

import com.example.app.entity.Building;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BuildingDTO {
    
    private Long id;
    private String name;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static BuildingDTO fromEntity(Building building) {
        BuildingDTO dto = new BuildingDTO();
        dto.setId(building.getId());
        dto.setName(building.getName());
        dto.setStatus(building.getStatus());
        dto.setCreatedAt(building.getCreatedAt());
        dto.setUpdatedAt(building.getUpdatedAt());
        return dto;
    }
}