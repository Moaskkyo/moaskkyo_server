package com.moaskkyo.server.domain.teacher.presentation;

import com.moaskkyo.server.domain.teacher.presentation.dto.request.CreateTeacherRequest;
import com.moaskkyo.server.domain.teacher.presentation.dto.response.CreateTeacherResponse;
import com.moaskkyo.server.domain.teacher.service.CreateTeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final CreateTeacherService createTeacherService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateTeacherResponse createTeacher(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateTeacherRequest request) {
        return createTeacherService.execute(Long.valueOf(jwt.getSubject()), request);
    }
}
