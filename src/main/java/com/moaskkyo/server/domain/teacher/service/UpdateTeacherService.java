package com.moaskkyo.server.domain.teacher.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.place.domain.repository.PlaceRepository;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.school.domain.repository.SchoolRepository;
import com.moaskkyo.server.domain.subject.domain.Subject;
import com.moaskkyo.server.domain.subject.domain.repository.SubjectRepository;
import com.moaskkyo.server.domain.teacher.domain.Teacher;
import com.moaskkyo.server.domain.teacher.domain.repository.TeacherRepository;
import com.moaskkyo.server.domain.teacher.presentation.dto.request.UpdateTeacherRequest;
import com.moaskkyo.server.domain.teacher.presentation.dto.response.UpdateTeacherResponse;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import com.moaskkyo.server.global.error.ErrorResponse.FieldErrorDetail;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateTeacherService {

    private final AdminRepository adminRepository;
    private final SchoolRepository schoolRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final PlaceRepository placeRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public UpdateTeacherResponse execute(Long adminId, Long teacherId, UpdateTeacherRequest request) {
        validateRequest(teacherId, request);

        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        School school = schoolRepository.findByIdForUpdate(schoolId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SCHOOL_NOT_FOUND));
        Teacher teacher = teacherRepository.findByTeacherIdAndSchool(teacherId, school)
                .orElseThrow(() -> new BusinessException(ErrorCode.TEACHER_NOT_FOUND));

        String name = request.getName();
        if (name != null && !name.equals(teacher.getOriginalName())) {
            renameTeacher(school, teacher, name, request.getConfirmSameName());
        }
        if (request.isSubjectIdSpecified()) {
            Long subjectId = request.getSubjectId();
            Subject subject = subjectId == null ? null
                    : subjectRepository.findBySubjectIdAndSchoolSchoolId(subjectId, schoolId)
                            .orElseThrow(() -> new BusinessException(ErrorCode.SUBJECT_NOT_FOUND));
            teacher.changeSubject(subject);
        }
        if (request.isPlaceIdSpecified()) {
            // 교무실은 장소 관리에서 먼저 등록한 것 중에서 고른다. null이면 연결을 해제한다.
            Place place = request.getPlaceId() == null ? null
                    : placeRepository.findByPlaceIdAndSchool(request.getPlaceId(), school)
                            .orElseThrow(() -> new BusinessException(ErrorCode.PLACE_NOT_FOUND));
            teacher.changePlace(place);
        }
        return UpdateTeacherResponse.from(teacher);
    }

    private void renameTeacher(School school, Teacher teacher, String name, Boolean confirmSameName) {
        String previousName = teacher.getOriginalName();
        List<Teacher> sameNameTeachers = teacherRepository.findAllBySchoolAndNameOrderByTeacherId(school, name)
                .stream()
                .filter(other -> !other.getTeacherId().equals(teacher.getTeacherId()))
                .toList();
        teacher.rename(name, TeacherNameSuffix.assign(sameNameTeachers, confirmSameName));

        List<Teacher> remainingTeachers = teacherRepository.findAllBySchoolAndNameOrderByTeacherId(school, previousName);
        if (remainingTeachers.size() == 1) {
            remainingTeachers.getFirst().clearSuffix();
        }
    }

    private void validateRequest(Long teacherId, UpdateTeacherRequest request) {
        if (teacherId <= 0) {
            throw invalidField("teacherId", "선생님 ID는 양의 정수로 입력해 주세요.");
        }
        if (!request.isNameSpecified() && !request.isSubjectIdSpecified()
                && !request.isPlaceIdSpecified()) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "수정할 정보를 입력해 주세요.");
        }
        if (request.isNameSpecified() && request.getName() == null) {
            throw invalidField("name", "선생님 이름을 입력해 주세요.");
        }
        if (request.getSubjectId() != null && request.getSubjectId() <= 0) {
            throw invalidField("subjectId", "과목 ID는 양의 정수로 입력해 주세요.");
        }
        if (request.getPlaceId() != null && request.getPlaceId() <= 0) {
            throw invalidField("placeId", "교무실 ID는 양의 정수로 입력해 주세요.");
        }
    }

    private BusinessException invalidField(String field, String message) {
        ErrorCode code = ErrorCode.VALIDATION_FAILED;
        return new BusinessException(code, code.getMessage(), List.of(new FieldErrorDetail(field, message)));
    }
}
