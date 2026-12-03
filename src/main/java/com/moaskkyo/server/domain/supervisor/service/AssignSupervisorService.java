package com.moaskkyo.server.domain.supervisor.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.school.domain.repository.SchoolRepository;
import com.moaskkyo.server.domain.supervisor.domain.Supervisor;
import com.moaskkyo.server.domain.supervisor.domain.repository.SupervisorRepository;
import com.moaskkyo.server.domain.supervisor.presentation.dto.request.AssignSupervisorRequest;
import com.moaskkyo.server.domain.supervisor.presentation.dto.response.AdminSupervisorSummaryResponse;
import com.moaskkyo.server.domain.teacher.domain.Teacher;
import com.moaskkyo.server.domain.teacher.domain.repository.TeacherRepository;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AssignSupervisorService {

    private final AdminRepository adminRepository;
    private final SchoolRepository schoolRepository;
    private final TeacherRepository teacherRepository;
    private final SupervisorRepository supervisorRepository;

    // 날짜 · 층에 이미 선생님이 있으면 새 선생님으로 바꾼다. (등록과 변경을 함께 처리)
    @Transactional
    public AdminSupervisorSummaryResponse execute(Long adminId, AssignSupervisorRequest request) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        // 같은 날짜 · 층을 동시에 배정해도 한 명만 남도록 학교 단위로 잠근다.
        School school = schoolRepository.findByIdForUpdate(schoolId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SCHOOL_NOT_FOUND));
        Teacher teacher = teacherRepository.findByTeacherIdAndSchool(request.getTeacherId(), school)
                .orElseThrow(() -> new BusinessException(ErrorCode.TEACHER_NOT_FOUND));

        supervisorRepository.deleteAllBySchoolIdAndDateAndFloor(schoolId, request.getDate(), request.getFloor());
        supervisorRepository.save(Supervisor.builder()
                .teacher(teacher)
                .date(request.getDate())
                .floor(request.getFloor())
                .build());

        return AdminSupervisorSummaryResponse.builder()
                .floor(request.getFloor())
                .teacherId(teacher.getTeacherId())
                .teacherName(teacher.getDisplayName())
                .build();
    }
}
