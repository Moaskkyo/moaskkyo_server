package com.moaskkyo.server.domain.calendar.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.calendar.domain.Academic;
import com.moaskkyo.server.domain.calendar.domain.repository.AcademicRepository;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteAcademicScheduleService {

    private final AdminRepository adminRepository;
    private final AcademicRepository academicRepository;

    @Transactional
    public void execute(Long adminId, Long academicId) {
        School school = adminRepository.findSchoolByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        Academic academic = academicRepository.findByAcademicIdAndSchool(academicId, school)
                .orElseThrow(() -> new BusinessException(ErrorCode.CALENDAR_SCHEDULE_NOT_FOUND));

        academicRepository.delete(academic);
    }
}
