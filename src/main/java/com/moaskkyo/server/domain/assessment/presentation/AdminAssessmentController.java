package com.moaskkyo.server.domain.assessment.presentation;

import com.moaskkyo.server.domain.assessment.presentation.dto.request.CreateAssessmentRequest;
import com.moaskkyo.server.domain.assessment.presentation.dto.request.UpdateAssessmentRequest;
import com.moaskkyo.server.domain.assessment.presentation.dto.response.AssessmentSummaryResponse;
import com.moaskkyo.server.domain.assessment.presentation.dto.response.GetAssessmentListResponse;
import com.moaskkyo.server.domain.assessment.service.CreateAssessmentService;
import com.moaskkyo.server.domain.assessment.service.DeleteAssessmentService;
import com.moaskkyo.server.domain.assessment.service.GetAssessmentListService;
import com.moaskkyo.server.domain.assessment.service.UpdateAssessmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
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
@RequestMapping("/api/admin/assessments")
@RequiredArgsConstructor
public class AdminAssessmentController {

    private final GetAssessmentListService getAssessmentListService;
    private final CreateAssessmentService createAssessmentService;
    private final UpdateAssessmentService updateAssessmentService;
    private final DeleteAssessmentService deleteAssessmentService;

    // schoolYear를 비우면 현재 학년도
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public GetAssessmentListResponse getAssessmentList(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) @Positive Integer schoolYear) {
        return getAssessmentListService.execute(Long.parseLong(jwt.getSubject()), schoolYear);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssessmentSummaryResponse createAssessment(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateAssessmentRequest request) {
        return createAssessmentService.execute(Long.parseLong(jwt.getSubject()), request);
    }

    @PatchMapping("/{assessmentId}")
    @ResponseStatus(HttpStatus.OK)
    public AssessmentSummaryResponse updateAssessment(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long assessmentId,
            @Valid @RequestBody UpdateAssessmentRequest request) {
        return updateAssessmentService.execute(Long.parseLong(jwt.getSubject()), assessmentId, request);
    }

    @DeleteMapping("/{assessmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAssessment(@AuthenticationPrincipal Jwt jwt, @PathVariable Long assessmentId) {
        deleteAssessmentService.execute(Long.parseLong(jwt.getSubject()), assessmentId);
    }
}
