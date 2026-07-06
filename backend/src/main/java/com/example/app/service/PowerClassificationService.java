package com.example.app.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class PowerClassificationService {
    
    private static final String POWER_CLASSIFICATION_KEY = "charging:power:classification";
    private static final long CACHE_EXPIRE_HOURS = 24;
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    
    @PostConstruct
    public void init() {
        if (!redisTemplate.hasKey(POWER_CLASSIFICATION_KEY)) {
            initDefaultClassification();
        }
    }
    
    private void initDefaultClassification() {
        List<Map<String, Object>> classifications = new ArrayList<>();
        
        Map<String, Object> lowPower = new HashMap<>();
        lowPower.put("id", 1);
        lowPower.put("name", "低功率");
        lowPower.put("minPower", 0.0);
        lowPower.put("maxPower", 0.5);
        lowPower.put("description", "适用于小型电动车");
        classifications.add(lowPower);
        
        Map<String, Object> mediumPower = new HashMap<>();
        mediumPower.put("id", 2);
        mediumPower.put("name", "中功率");
        mediumPower.put("minPower", 0.5);
        mediumPower.put("maxPower", 1.0);
        mediumPower.put("description", "适用于中型电动车");
        classifications.add(mediumPower);
        
        Map<String, Object> highPower = new HashMap<>();
        highPower.put("id", 3);
        highPower.put("name", "高功率");
        highPower.put("minPower", 1.0);
        highPower.put("maxPower", 3.0);
        highPower.put("description", "适用于大型电动车");
        classifications.add(highPower);
        
        try {
            String json = objectMapper.writeValueAsString(classifications);
            redisTemplate.opsForValue().set(POWER_CLASSIFICATION_KEY, json, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
            log.info("初始化充电桩功率分类模板到Redis");
        } catch (JsonProcessingException e) {
            log.error("序列化功率分类模板失败", e);
        }
    }
    
    public List<Map<String, Object>> getClassification() {
        Object cached = redisTemplate.opsForValue().get(POWER_CLASSIFICATION_KEY);
        if (cached != null) {
            try {
                String json = String.valueOf(cached);
                return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {});
            } catch (JsonProcessingException e) {
                log.error("反序列化功率分类模板失败", e);
            }
        }
        initDefaultClassification();
        return getClassification();
    }
    
    public void updateClassification(List<Map<String, Object>> classifications) {
        try {
            String json = objectMapper.writeValueAsString(classifications);
            redisTemplate.opsForValue().set(POWER_CLASSIFICATION_KEY, json, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
            log.info("更新充电桩功率分类模板");
        } catch (JsonProcessingException e) {
            log.error("序列化功率分类模板失败", e);
            throw new RuntimeException("更新功率分类模板失败", e);
        }
    }
    
    public void clearClassification() {
        redisTemplate.delete(POWER_CLASSIFICATION_KEY);
        log.info("清除充电桩功率分类模板缓存");
    }
}