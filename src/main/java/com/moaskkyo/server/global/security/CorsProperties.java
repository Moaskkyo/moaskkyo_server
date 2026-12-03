package com.moaskkyo.server.global.security;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

// 프론트 주소(scheme://host:port)만 허용한다. 환경변수 CORS_ALLOWED_ORIGINS에 쉼표로 구분해 넣는다.
@ConfigurationProperties(prefix = "cors")
public record CorsProperties(List<String> allowedOrigins) {
}
