package com.example.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BuildingRequest {
    
    @NotBlank(message = "楼栋名称不能为空")
    @Size(max = 100, message = "楼栋名称不能超过100个字符")
    private String name;
}