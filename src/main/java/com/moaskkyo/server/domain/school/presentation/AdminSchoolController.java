package com.moaskkyo.server.domain.school.presentation;

import com.moaskkyo.server.domain.school.presentation.dto.response.GetAdminSchoolResponse;
import com.moaskkyo.server.domain.school.service.GetAdminSchoolService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/school")
@RequiredArgsConstructor
public class AdminSchoolController {

    private final GetAdminSchoolService getAdminSchoolService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public GetAdminSchoolResponse getSchool(@AuthenticationPrincipal Jwt jwt) {
        return getAdminSchoolService.execute(Long.parseLong(jwt.getSubject()));
    }
}
