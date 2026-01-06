package com.practice.security.service.impl;

import com.practice.security.service.ServiceMappingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ServiceMappingServiceImpl implements ServiceMappingService {

    private final Map<String, String> prefixToService;

    public ServiceMappingServiceImpl(@Value("#{${security.service-map.prefix-to-service}}") Map<String, String> prefixToService) {
        this.prefixToService = prefixToService;
    }

    @Override
    public String resolveServiceId(String path) {
        return prefixToService.entrySet().stream()
            .filter(entry -> path.startsWith("/" + entry.getKey()))
            .map(Map.Entry::getValue)
            .findFirst()
            .orElse("UNKNOWN");
    }
}
