package com.example.app.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "charging_pile")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChargingPile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "device_no", nullable = false, unique = true, length = 50)
    private String deviceNo;
    
    @Column(name = "rated_power", nullable = false)
    private Double ratedPower;
    
    @Column(name = "installation_location", length = 200)
    private String installationLocation;
    
    @Column(name = "building_id", nullable = false)
    private Long buildingId;
    
    @Column(name = "shed_id", nullable = false)
    private Long shedId;
    
    @Column(name = "status", nullable = false)
    private Integer status = 1;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "building_id", insertable = false, updatable = false)
    private Building building;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shed_id", insertable = false, updatable = false)
    private Shed shed;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}