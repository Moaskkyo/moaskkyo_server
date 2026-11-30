package com.moaskkyo.server.domain.admin.presentation;

import com.moaskkyo.server.domain.admin.presentation.dto.request.AdminLoginRequest;
import com.moaskkyo.server.domain.admin.presentation.dto.request.AdminRefreshTokenRequest;
import com.moaskkyo.server.domain.admin.presentation.dto.response.AdminLoginResponse;
import com.moaskkyo.server.domain.admin.presentation.dto.response.AdminRefreshTokenResponse;
import com.moaskkyo.server.domain.admin.service.AdminLoginService;
import com.moaskkyo.server.domain.admin.service.AdminRefreshTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminLoginService adminLoginService;
    private final AdminRefreshTokenService adminRefreshTokenService;

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public AdminLoginResponse login(@Valid @RequestBody AdminLoginRequest request) {
        return adminLoginService.execute(request);
    }

    @PostMapping("/refresh")
    @ResponseStatus(HttpStatus.OK)
    public AdminRefreshTokenResponse refresh(@Valid @RequestBody AdminRefreshTokenRequest request) {
        return adminRefreshTokenService.execute(request);
    }
}
