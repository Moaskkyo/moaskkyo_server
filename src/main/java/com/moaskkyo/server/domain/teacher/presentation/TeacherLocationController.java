package com.moaskkyo.server.domain.teacher.presentation;

import com.moaskkyo.server.domain.teacher.presentation.dto.response.GetTeacherLocationListResponse;
import com.moaskkyo.server.domain.teacher.service.GetTeacherLocationListService;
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
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
public class TeacherLocationController {

    private final GetTeacherLocationListService getTeacherLocationListService;

    @GetMapping("/locations")
    @ResponseStatus(HttpStatus.OK)
    public GetTeacherLocationListResponse getTeacherLocations(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return getTeacherLocationListService.execute(userId, role);
    }
}
