package com.moaskkyo.server.domain.teacher.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.school.domain.repository.SchoolRepository;
import com.moaskkyo.server.domain.supervisor.domain.repository.SupervisorRepository;
import com.moaskkyo.server.domain.teacher.domain.Teacher;
import com.moaskkyo.server.domain.teacher.domain.repository.TeacherRepository;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteTeacherService {

    private final AdminRepository adminRepository;
    private final SchoolRepository schoolRepository;
    private final TeacherRepository teacherRepository;
    private final SupervisorRepository supervisorRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void execute(Long adminId, Long teacherId) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        // 등록과 삭제가 같은 학교의 동명이인 접미사를 동시에 변경하지 않도록 한다.
        School school = schoolRepository.findByIdForUpdate(schoolId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SCHOOL_NOT_FOUND));
        Teacher teacher = teacherRepository.findByTeacherIdAndSchool(teacherId, school)
                .orElseThrow(() -> new BusinessException(ErrorCode.TEACHER_NOT_FOUND));

        supervisorRepository.deleteAllByTeacherId(teacherId);
        teacherRepository.delete(teacher);

        List<Teacher> remainingTeachers = teacherRepository.findAllBySchoolAndNameOrderByTeacherId(
                school, teacher.getOriginalName());
        if (remainingTeachers.size() == 1) {
            remainingTeachers.getFirst().clearSuffix();
        }
    }
}
