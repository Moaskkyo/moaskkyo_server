package com.moaskkyo.server.domain.exam.presentation;

import com.moaskkyo.server.domain.exam.domain.ExamType;
import com.moaskkyo.server.domain.exam.presentation.dto.request.UpdateExamTimetableRequest;
import com.moaskkyo.server.domain.exam.presentation.dto.response.ExamTimetableSummaryResponse;
import com.moaskkyo.server.domain.exam.presentation.dto.response.UpdateExamTimetableResponse;
import com.moaskkyo.server.domain.exam.service.DeleteExamTimetableService;
import com.moaskkyo.server.domain.exam.service.GetExamTimetableListService;
import com.moaskkyo.server.domain.exam.service.UpdateExamTimetableService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/exam-timetables")
@RequiredArgsConstructor
public class AdminExamTimetableController {

    private final GetExamTimetableListService getExamTimetableListService;
    private final UpdateExamTimetableService updateExamTimetableService;
    private final DeleteExamTimetableService deleteExamTimetableService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ExamTimetableSummaryResponse> getExamTimetableList(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam @Positive int schoolYear,
            @RequestParam @Min(1) @Max(2) int semester,
            @RequestParam ExamType type,
            @RequestParam @Positive int grade,
            @RequestParam(required = false) @Positive Integer classNumber) {
        return getExamTimetableListService.execute(Long.parseLong(jwt.getSubject()),
                schoolYear, semester, type, grade, classNumber);
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public UpdateExamTimetableResponse updateExamTimetable(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateExamTimetableRequest request) {
        return updateExamTimetableService.execute(Long.parseLong(jwt.getSubject()), request);
    }

    // classNumber를 비우면 학년 전체 반
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExamTimetable(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam @Positive int schoolYear,
            @RequestParam @Min(1) @Max(2) int semester,
            @RequestParam ExamType type,
            @RequestParam @Positive int grade,
            @RequestParam(required = false) @Positive Integer classNumber) {
        deleteExamTimetableService.execute(Long.parseLong(jwt.getSubject()),
                schoolYear, semester, type, grade, classNumber);
    }
}
