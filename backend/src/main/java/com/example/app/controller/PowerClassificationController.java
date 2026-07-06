package com.example.app.controller;

import com.example.app.dto.response.ApiResponse;
import com.example.app.service.PowerClassificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/power-classification")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PowerClassificationController {
    
    private final PowerClassificationService powerClassificationService;
    
    @GetMapping
    public ApiResponse<List<Map<String, Object>>> getClassification() {
        return ApiResponse.success(powerClassificationService.getClassification());
    }
    
    @PutMapping
    public ApiResponse<Void> updateClassification(@RequestBody List<Map<String, Object>> classifications) {
        powerClassificationService.updateClassification(classifications);
        return ApiResponse.success("更新成功", null);
    }
    
    @DeleteMapping
    public ApiResponse<Void> clearClassification() {
        powerClassificationService.clearClassification();
        return ApiResponse.success("清除成功", null);
    }
}