package com.moaskkyo.server.domain.setting.presentation;

import com.moaskkyo.server.domain.setting.presentation.dto.request.UpdateBirthdaySettingRequest;
import com.moaskkyo.server.domain.setting.presentation.dto.response.BirthdaySettingResponse;
import com.moaskkyo.server.domain.setting.presentation.dto.response.MainImageResponse;
import com.moaskkyo.server.domain.setting.service.GetBirthdaySettingService;
import com.moaskkyo.server.domain.setting.service.GetMainImageService;
import com.moaskkyo.server.domain.setting.service.UpdateBirthdaySettingService;
import com.moaskkyo.server.domain.setting.service.UpdateMainImageService;
import com.moaskkyo.server.global.auth.JwtTokenProvider;
import com.moaskkyo.server.global.auth.Role;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/setting")
@RequiredArgsConstructor
public class SettingController {

    private final GetBirthdaySettingService getBirthdaySettingService;
    private final UpdateBirthdaySettingService updateBirthdaySettingService;
    private final GetMainImageService getMainImageService;
    private final UpdateMainImageService updateMainImageService;

    @GetMapping("/birthday")
    @ResponseStatus(HttpStatus.OK)
    public BirthdaySettingResponse getBirthdaySetting(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return getBirthdaySettingService.execute(userId, role);
    }

    @PatchMapping("/birthday")
    @ResponseStatus(HttpStatus.OK)
    public BirthdaySettingResponse updateBirthdaySetting(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateBirthdaySettingRequest request) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return updateBirthdaySettingService.execute(userId, role, request);
    }

    @GetMapping("/image")
    @ResponseStatus(HttpStatus.OK)
    public MainImageResponse getMainImage(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return getMainImageService.execute(userId, role);
    }

    @PutMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public MainImageResponse updateMainImage(
            @AuthenticationPrincipal Jwt jwt,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return updateMainImageService.execute(userId, role, image);
    }
}
