package com.moaskkyo.server.domain.assessment.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.assessment.domain.Assessment;
import com.moaskkyo.server.domain.assessment.domain.AssessmentClass;
import com.moaskkyo.server.domain.assessment.domain.repository.AssessmentClassRepository;
import com.moaskkyo.server.domain.assessment.domain.repository.AssessmentRepository;
import com.moaskkyo.server.domain.assessment.presentation.dto.response.AssessmentSummaryResponse;
import com.moaskkyo.server.domain.assessment.presentation.dto.response.GetAssessmentListResponse;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetAssessmentListService {

    // 학년도는 3월 1일에 바뀐다.
    private static final int SCHOOL_YEAR_START_MONTH = 3;

    private final AdminRepository adminRepository;
    private final AssessmentRepository assessmentRepository;
    private final AssessmentClassRepository assessmentClassRepository;
    private final Clock clock;

    // 목록 필터(과목 · 학년 · 반)와 검색은 화면에서 하므로 학년도의 수행평가를 모두 내려준다.
    @Transactional(readOnly = true)
    public GetAssessmentListResponse execute(Long adminId, Integer schoolYear) {
        School school = adminRepository.findSchoolByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        LocalDate today = LocalDate.now(clock);
        int targetSchoolYear = schoolYear != null ? schoolYear
                : today.getMonthValue() >= SCHOOL_YEAR_START_MONTH ? today.getYear() : today.getYear() - 1;

        List<Assessment> assessments = assessmentRepository.findAllBySchoolAndSchoolYear(school, targetSchoolYear);
        Map<Long, List<Integer>> classNumbersByAssessmentId = assessmentClassRepository.findAllByAssessmentIn(assessments)
                .stream()
                .collect(Collectors.groupingBy(assessmentClass -> assessmentClass.getAssessment().getAssessmentId(),
                        Collectors.mapping(AssessmentClass::getClassNumber, Collectors.toList())));

        return GetAssessmentListResponse.builder()
                .schoolYear(targetSchoolYear)
                .items(assessments.stream()
                        .map(assessment -> AssessmentSummaryResponse.of(assessment,
                                classNumbersByAssessmentId.getOrDefault(assessment.getAssessmentId(), List.of())
                                        .stream().sorted().toList()))
                        .toList())
                .build();
    }
}
