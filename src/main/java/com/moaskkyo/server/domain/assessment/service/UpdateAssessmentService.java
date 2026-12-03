package com.moaskkyo.server.domain.assessment.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.assessment.domain.Assessment;
import com.moaskkyo.server.domain.assessment.domain.AssessmentClass;
import com.moaskkyo.server.domain.assessment.domain.repository.AssessmentClassRepository;
import com.moaskkyo.server.domain.assessment.domain.repository.AssessmentRepository;
import com.moaskkyo.server.domain.assessment.presentation.dto.request.UpdateAssessmentRequest;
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
public class UpdateAssessmentService {

    // 학년도는 3월 1일에 바뀐다.
    private static final int SCHOOL_YEAR_START_MONTH = 3;

    private final AdminRepository adminRepository;
    private final SubjectRepository subjectRepository;
    private final AssessmentRepository assessmentRepository;
    private final AssessmentClassRepository assessmentClassRepository;

    // 받은 값으로 전부 바꾼다. 대상 반은 지우고 다시 저장한다.
    @Transactional
    public AssessmentSummaryResponse execute(Long adminId, Long assessmentId, UpdateAssessmentRequest request) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED);
        }
        School school = adminRepository.findSchoolByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        Assessment assessment = assessmentRepository.findByAssessmentIdAndSchool(assessmentId, school)
                .orElseThrow(() -> new BusinessException(ErrorCode.ASSESSMENT_NOT_FOUND));
        Subject subject = subjectRepository.findBySubjectIdAndSchoolSchoolId(request.getSubjectId(), school.getSchoolId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SUBJECT_NOT_FOUND));

        int schoolYear = request.getStartDate().getMonthValue() >= SCHOOL_YEAR_START_MONTH
                ? request.getStartDate().getYear() : request.getStartDate().getYear() - 1;
        assessment.update(subject, schoolYear, request.getGrade(), request.getTitle(),
                request.getStartDate(), request.getEndDate(), request.getContent());

        List<Integer> classNumbers = request.getClassNumbers().stream().distinct().sorted().toList();
        assessmentClassRepository.deleteAllByAssessment(assessment);
        assessmentClassRepository.saveAll(classNumbers.stream()
                .map(classNumber -> AssessmentClass.builder()
                        .assessment(assessment)
                        .classNumber(classNumber)
                        .build())
                .toList());
        return AssessmentSummaryResponse.of(assessment, classNumbers);
    }
}
