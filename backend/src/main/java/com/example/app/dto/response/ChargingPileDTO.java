package com.example.app.dto.response;

import com.example.app.entity.ChargingPile;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChargingPileDTO {
    
    private Long id;
    private String deviceNo;
    private Double ratedPower;
    private String installationLocation;
    private Long buildingId;
    private String buildingName;
    private Long shedId;
    private String shedName;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static ChargingPileDTO fromEntity(ChargingPile pile) {
        ChargingPileDTO dto = new ChargingPileDTO();
        dto.setId(pile.getId());
        dto.setDeviceNo(pile.getDeviceNo());
        dto.setRatedPower(pile.getRatedPower());
        dto.setInstallationLocation(pile.getInstallationLocation());
        dto.setBuildingId(pile.getBuildingId());
        dto.setShedId(pile.getShedId());
        dto.setStatus(pile.getStatus());
        dto.setCreatedAt(pile.getCreatedAt());
        dto.setUpdatedAt(pile.getUpdatedAt());
        return dto;
    }
    
    public static ChargingPileDTO fromEntityWithNames(ChargingPile pile, String buildingName, String shedName) {
        ChargingPileDTO dto = fromEntity(pile);
        dto.setBuildingName(buildingName);
        dto.setShedName(shedName);
        return dto;
    }
}