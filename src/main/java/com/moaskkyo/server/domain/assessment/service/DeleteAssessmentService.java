package com.moaskkyo.server.domain.assessment.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.assessment.domain.Assessment;
import com.moaskkyo.server.domain.assessment.domain.repository.AssessmentClassRepository;
import com.moaskkyo.server.domain.assessment.domain.repository.AssessmentRepository;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteAssessmentService {

    private final AdminRepository adminRepository;
    private final AssessmentRepository assessmentRepository;
    private final AssessmentClassRepository assessmentClassRepository;

    @Transactional
    public void execute(Long adminId, Long assessmentId) {
        School school = adminRepository.findSchoolByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        Assessment assessment = assessmentRepository.findByAssessmentIdAndSchool(assessmentId, school)
                .orElseThrow(() -> new BusinessException(ErrorCode.ASSESSMENT_NOT_FOUND));

        assessmentClassRepository.deleteAllByAssessment(assessment);
        assessmentRepository.delete(assessment);
    }
}
