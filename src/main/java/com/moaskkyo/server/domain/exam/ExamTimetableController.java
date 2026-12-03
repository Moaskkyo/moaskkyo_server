package com.moaskkyo.server.domain.exam;

import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import com.moaskkyo.server.domain.exam.presentation.dto.request.UpdateExamTimetableRequest;
import com.moaskkyo.server.domain.exam.presentation.dto.response.UpdateExamTimetableResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/exam-timetables")
@RequiredArgsConstructor
public class ExamTimetableController {

    private final ExamTimetableService service;

    private final UpdateExamTimetableService updateService;

    @PutMapping
    public UpdateExamTimetableResponse update(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateExamTimetableRequest request) {
        return updateService.execute(adminId(jwt), request);
    }

    @GetMapping
    public List<ExamTimetableService.Entry> timetable(@AuthenticationPrincipal Jwt jwt,
            @RequestParam @Positive int schoolYear, @RequestParam @Min(1) @Max(2) int semester,
            @RequestParam @NotBlank String type, @RequestParam @Positive int grade,
            @RequestParam(required = false) @Positive Integer classNumber) {
        return service.timetable(adminId(jwt), schoolYear, semester, type, grade, classNumber);
    }

    private long adminId(Jwt jwt) {
        try {
            return Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
    }
}
