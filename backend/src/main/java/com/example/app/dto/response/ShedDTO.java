package com.example.app.dto.response;

import com.example.app.entity.Shed;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShedDTO {
    
    private Long id;
    private String name;
    private Long buildingId;
    private String buildingName;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static ShedDTO fromEntity(Shed shed) {
        ShedDTO dto = new ShedDTO();
        dto.setId(shed.getId());
        dto.setName(shed.getName());
        dto.setBuildingId(shed.getBuildingId());
        dto.setStatus(shed.getStatus());
        dto.setCreatedAt(shed.getCreatedAt());
        dto.setUpdatedAt(shed.getUpdatedAt());
        return dto;
    }
    
    public static ShedDTO fromEntityWithBuilding(Shed shed, String buildingName) {
        ShedDTO dto = fromEntity(shed);
        dto.setBuildingName(buildingName);
        return dto;
    }
}