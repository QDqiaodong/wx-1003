package com.example.app.controller;

import com.example.app.dto.request.BuildingRequest;
import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.BuildingDTO;
import com.example.app.service.BuildingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/buildings")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BuildingController {
    
    private final BuildingService buildingService;
    
    @GetMapping
    public ApiResponse<List<BuildingDTO>> list(@RequestParam(defaultValue = "false") boolean activeOnly) {
        List<BuildingDTO> buildings = activeOnly ? buildingService.findActive() : buildingService.findAll();
        return ApiResponse.success(buildings);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<BuildingDTO> getById(@PathVariable Long id) {
        return ApiResponse.success(buildingService.findById(id));
    }
    
    @PostMapping
    public ApiResponse<BuildingDTO> create(@Valid @RequestBody BuildingRequest request) {
        return ApiResponse.success("创建成功", buildingService.create(request));
    }
    
    @PutMapping("/{id}")
    public ApiResponse<BuildingDTO> update(@PathVariable Long id, @Valid @RequestBody BuildingRequest request) {
        return ApiResponse.success("更新成功", buildingService.update(id, request));
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        buildingService.delete(id);
        return ApiResponse.success("停用成功", null);
    }
    
    @PostMapping("/{id}/activate")
    public ApiResponse<Void> activate(@PathVariable Long id) {
        buildingService.activate(id);
        return ApiResponse.success("启用成功", null);
    }
}