package com.example.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ShedRequest {
    
    @NotBlank(message = "停车棚名称不能为空")
    @Size(max = 100, message = "停车棚名称不能超过100个字符")
    private String name;
    
    @NotNull(message = "所属楼栋ID不能为空")
    private Long buildingId;
}