package com.example.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChargingPileRequest {
    
    @NotBlank(message = "设备编号不能为空")
    @Size(max = 50, message = "设备编号不能超过50个字符")
    private String deviceNo;
    
    @NotNull(message = "额定功率不能为空")
    @Positive(message = "额定功率必须为正数")
    private Double ratedPower;
    
    @Size(max = 200, message = "安装位置不能超过200个字符")
    private String installationLocation;
    
    @NotNull(message = "所属楼栋ID不能为空")
    private Long buildingId;
    
    @NotNull(message = "所属停车棚ID不能为空")
    private Long shedId;
}