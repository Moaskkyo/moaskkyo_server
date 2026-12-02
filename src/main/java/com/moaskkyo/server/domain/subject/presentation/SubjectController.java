package com.moaskkyo.server.domain.subject.presentation;

import com.moaskkyo.server.domain.subject.presentation.dto.response.GetSubjectListResponse;
import com.moaskkyo.server.domain.subject.service.GetSubjectListService;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private final GetSubjectListService service;

    @GetMapping
    public GetSubjectListResponse getSubjects(@AuthenticationPrincipal Jwt jwt) {
        Long adminId;
        try {
            adminId = Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return service.execute(adminId);
    }
}
