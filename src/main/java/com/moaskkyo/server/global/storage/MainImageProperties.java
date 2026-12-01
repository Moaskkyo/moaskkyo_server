package com.moaskkyo.server.global.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "main-image")
public record MainImageProperties(String directory, long maxSizeBytes) {
}
