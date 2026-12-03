package com.moaskkyo.server.domain.exam.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.exam.domain.ExamType;
import com.moaskkyo.server.domain.exam.domain.repository.ExamTimetableRepository;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteExamTimetableService {

    private final AdminRepository adminRepository;
    private final ExamTimetableRepository examTimetableRepository;

    // 지울 시간표가 없어도 결과가 같으므로 404 없이 성공으로 응답한다.
    @Transactional
    public void execute(Long adminId, int schoolYear, int semester, ExamType type, int grade, Integer classNumber) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));

        examTimetableRepository.deleteAllByExam(schoolId, schoolYear, semester, type, grade, classNumber);
    }
}
