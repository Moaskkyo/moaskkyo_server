package com.moaskkyo.server.domain.setting.presentation;

import com.moaskkyo.server.domain.setting.presentation.dto.response.BirthdaySettingResponse;
import com.moaskkyo.server.domain.setting.service.GetBirthdaySettingService;
import com.moaskkyo.server.global.auth.JwtTokenProvider;
import com.moaskkyo.server.global.auth.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/setting")
@RequiredArgsConstructor
public class SettingController {

    private final GetBirthdaySettingService getBirthdaySettingService;

    @GetMapping("/birthday")
    @ResponseStatus(HttpStatus.OK)
    public BirthdaySettingResponse getBirthdaySetting(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return getBirthdaySettingService.execute(userId, role);
    }
}
