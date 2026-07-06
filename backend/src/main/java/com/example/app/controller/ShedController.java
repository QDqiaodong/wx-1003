package com.example.app.controller;

import com.example.app.dto.request.ShedRequest;
import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.ShedDTO;
import com.example.app.service.ShedService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sheds")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ShedController {
    
    private final ShedService shedService;
    
    @GetMapping
    public ApiResponse<List<ShedDTO>> list() {
        return ApiResponse.success(shedService.findAll());
    }
    
    @GetMapping("/building/{buildingId}")
    public ApiResponse<List<ShedDTO>> listByBuilding(@PathVariable Long buildingId, 
                                                     @RequestParam(defaultValue = "false") boolean activeOnly) {
        List<ShedDTO> sheds = activeOnly ? shedService.findActiveByBuildingId(buildingId) 
                                         : shedService.findByBuildingId(buildingId);
        return ApiResponse.success(sheds);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<ShedDTO> getById(@PathVariable Long id) {
        return ApiResponse.success(shedService.findById(id));
    }
    
    @PostMapping
    public ApiResponse<ShedDTO> create(@Valid @RequestBody ShedRequest request) {
        return ApiResponse.success("创建成功", shedService.create(request));
    }
    
    @PutMapping("/{id}")
    public ApiResponse<ShedDTO> update(@PathVariable Long id, @Valid @RequestBody ShedRequest request) {
        return ApiResponse.success("更新成功", shedService.update(id, request));
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        shedService.delete(id);
        return ApiResponse.success("停用成功", null);
    }
    
    @PostMapping("/{id}/activate")
    public ApiResponse<Void> activate(@PathVariable Long id) {
        shedService.activate(id);
        return ApiResponse.success("启用成功", null);
    }
}