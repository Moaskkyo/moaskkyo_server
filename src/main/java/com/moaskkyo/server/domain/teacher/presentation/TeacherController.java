package com.moaskkyo.server.domain.teacher.presentation;

import com.moaskkyo.server.domain.teacher.presentation.dto.request.CreateTeacherRequest;
import com.moaskkyo.server.domain.teacher.presentation.dto.request.UpdateTeacherRequest;
import com.moaskkyo.server.domain.teacher.presentation.dto.response.CreateTeacherResponse;
import com.moaskkyo.server.domain.teacher.presentation.dto.response.GetTeacherListResponse;
import com.moaskkyo.server.domain.teacher.presentation.dto.response.UpdateTeacherResponse;
import com.moaskkyo.server.domain.teacher.service.CreateTeacherService;
import com.moaskkyo.server.domain.teacher.service.DeleteTeacherService;
import com.moaskkyo.server.domain.teacher.service.GetTeacherListService;
import com.moaskkyo.server.domain.teacher.service.UpdateTeacherService;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import com.moaskkyo.server.global.error.ErrorResponse.FieldErrorDetail;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final CreateTeacherService createTeacherService;
    private final GetTeacherListService getTeacherListService;
    private final DeleteTeacherService deleteTeacherService;
    private final UpdateTeacherService updateTeacherService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateTeacherResponse createTeacher(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateTeacherRequest request) {
        return createTeacherService.execute(Long.valueOf(jwt.getSubject()), request);
    }

    @GetMapping
    public GetTeacherListResponse getTeachers(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "floor", required = false) String floor) {
        return getTeacherListService.execute(getAdminId(jwt), name, parseFloor(floor));
    }

    @DeleteMapping("/{teacherId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTeacher(@AuthenticationPrincipal Jwt jwt, @PathVariable Long teacherId) {
        deleteTeacherService.execute(getAdminId(jwt), teacherId);
    }

    @PatchMapping("/{teacherId}")
    public UpdateTeacherResponse updateTeacher(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("teacherId") Long teacherId,
            @Valid @RequestBody UpdateTeacherRequest request) {
        return updateTeacherService.execute(getAdminId(jwt), teacherId, request);
    }

    private Long getAdminId(Jwt jwt) {
        try {
            return Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
    }

    private Integer parseFloor(String floor) {
        if (floor == null) {
            return null;
        }

        try {
            return Integer.valueOf(floor);
        } catch (NumberFormatException e) {
            ErrorCode code = ErrorCode.VALIDATION_FAILED;
            throw new BusinessException(code, code.getMessage(),
                    List.of(new FieldErrorDetail("floor", "층은 정수로 입력해 주세요.")));
        }
    }
}
