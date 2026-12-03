package com.moaskkyo.server.domain.assessment.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.assessment.domain.Assessment;
import com.moaskkyo.server.domain.assessment.domain.AssessmentClass;
import com.moaskkyo.server.domain.assessment.domain.repository.AssessmentClassRepository;
import com.moaskkyo.server.domain.assessment.domain.repository.AssessmentRepository;
import com.moaskkyo.server.domain.assessment.presentation.dto.request.CreateAssessmentRequest;
import com.moaskkyo.server.domain.assessment.presentation.dto.response.AssessmentSummaryResponse;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.subject.domain.Subject;
import com.moaskkyo.server.domain.subject.domain.repository.SubjectRepository;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateAssessmentService {

    // 학년도는 3월 1일에 바뀐다.
    private static final int SCHOOL_YEAR_START_MONTH = 3;

    private final AdminRepository adminRepository;
    private final SubjectRepository subjectRepository;
    private final AssessmentRepository assessmentRepository;
    private final AssessmentClassRepository assessmentClassRepository;

    @Transactional
    public AssessmentSummaryResponse execute(Long adminId, CreateAssessmentRequest request) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED);
        }
        School school = adminRepository.findSchoolByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        Subject subject = subjectRepository.findBySubjectIdAndSchoolSchoolId(request.getSubjectId(), school.getSchoolId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBJECT_NOT_FOUND));

        // 학년도는 시작일 기준으로 정한다.
        int schoolYear = request.getStartDate().getMonthValue() >= SCHOOL_YEAR_START_MONTH
                ? request.getStartDate().getYear() : request.getStartDate().getYear() - 1;
        Assessment assessment = assessmentRepository.save(Assessment.builder()
                .school(school)
                .subject(subject)
                .schoolYear(schoolYear)
                .grade(request.getGrade())
                .title(request.getTitle())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .content(request.getContent())
                .build());

        List<Integer> classNumbers = request.getClassNumbers().stream().distinct().sorted().toList();
        assessmentClassRepository.saveAll(classNumbers.stream()
                .map(classNumber -> AssessmentClass.builder()
                        .assessment(assessment)
                        .classNumber(classNumber)
                        .build())
                .toList());
        return AssessmentSummaryResponse.of(assessment, classNumbers);
    }
}
