package com.moaskkyo.server.domain.exam.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.exam.domain.ExamType;
import com.moaskkyo.server.domain.exam.domain.repository.ExamTimetableRepository;
import com.moaskkyo.server.domain.exam.presentation.dto.response.ExamTimetableSummaryResponse;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetExamTimetableListService {

    private final AdminRepository adminRepository;
    private final ExamTimetableRepository examTimetableRepository;

    @Transactional(readOnly = true)
    public List<ExamTimetableSummaryResponse> execute(Long adminId, int schoolYear, int semester,
            ExamType type, int grade, Integer classNumber) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));

        return examTimetableRepository.findAllByExam(schoolId, schoolYear, semester, type, grade, classNumber)
                .stream()
                .map(examTimetable -> ExamTimetableSummaryResponse.builder()
                        .date(examTimetable.getDate())
                        .period(examTimetable.getPeriod())
                        .grade(examTimetable.getGrade())
                        .classNumber(examTimetable.getClassNumber())
                        .subjectId(examTimetable.getSubject() == null ? null : examTimetable.getSubject().getSubjectId())
                        .subjectName(examTimetable.getSubjectName())
                        .build())
                .toList();
    }
}
