package com.moaskkyo.server.domain.supervisor.presentation;

import com.moaskkyo.server.domain.supervisor.presentation.dto.response.GetSupervisorListResponse;
import com.moaskkyo.server.domain.supervisor.service.GetSupervisorListService;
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
@RequestMapping("/api/supervisors")
@RequiredArgsConstructor
public class SupervisorController {

    private final GetSupervisorListService getSupervisorListService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public GetSupervisorListResponse getSupervisorList(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return getSupervisorListService.execute(userId, role);
    }
}
