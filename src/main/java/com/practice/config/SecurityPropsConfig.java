package com.practice.config;

import com.practice.security.model.ServiceMapProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ServiceMapProperties.class)
public class SecurityPropsConfig {
}
