package com.example.app.controller;

import com.example.app.dto.request.ChargingPileRequest;
import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.ChargingPileDTO;
import com.example.app.service.ChargingPileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/charging-piles")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ChargingPileController {
    
    private final ChargingPileService chargingPileService;
    
    @GetMapping
    public ApiResponse<List<ChargingPileDTO>> list() {
        return ApiResponse.success(chargingPileService.findAll());
    }
    
    @GetMapping("/building/{buildingId}")
    public ApiResponse<List<ChargingPileDTO>> listByBuilding(@PathVariable Long buildingId) {
        return ApiResponse.success(chargingPileService.findByBuildingId(buildingId));
    }
    
    @GetMapping("/shed/{shedId}")
    public ApiResponse<List<ChargingPileDTO>> listByShed(@PathVariable Long shedId) {
        return ApiResponse.success(chargingPileService.findByShedId(shedId));
    }
    
    @GetMapping("/{id}")
    public ApiResponse<ChargingPileDTO> getById(@PathVariable Long id) {
        return ApiResponse.success(chargingPileService.findById(id));
    }
    
    @PostMapping
    public ApiResponse<ChargingPileDTO> create(@Valid @RequestBody ChargingPileRequest request) {
        return ApiResponse.success("创建成功", chargingPileService.create(request));
    }
    
    @PutMapping("/{id}")
    public ApiResponse<ChargingPileDTO> update(@PathVariable Long id, @Valid @RequestBody ChargingPileRequest request) {
        return ApiResponse.success("更新成功", chargingPileService.update(id, request));
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        chargingPileService.delete(id);
        return ApiResponse.success("停用成功", null);
    }
    
    @PostMapping("/{id}/activate")
    public ApiResponse<Void> activate(@PathVariable Long id) {
        chargingPileService.activate(id);
        return ApiResponse.success("启用成功", null);
    }
}