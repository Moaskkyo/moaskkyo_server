package com.moaskkyo.server.domain.teacher.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.place.domain.PlaceType;
import com.moaskkyo.server.domain.place.domain.repository.PlaceRepository;
import com.moaskkyo.server.domain.place.presentation.dto.request.CreatePlaceRequest;
import com.moaskkyo.server.domain.place.service.CreatePlaceService;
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
    private final CreatePlaceService createPlaceService;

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
        if (request.isFloorSpecified()) {
            Place place = request.getFloor() == null ? null
                    : resolveOffice(adminId, school, request.getFloor(), request.getOfficeName());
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

    private Place resolveOffice(Long adminId, School school, int floor, String officeName) {
        PlaceType type = PlaceType.TEACHER_OFFICE;
        if (!placeRepository.existsBySchoolSchoolIdAndTypeAndFloor(school.getSchoolId(), type, floor)) {
            throw invalidField("floor", "소속 학교의 교무실 층을 선택해 주세요.");
        }
        return placeRepository.findBySchoolAndTypeAndFloorAndName(school, type, floor, officeName)
                .orElseGet(() -> {
                    Long placeId = createPlaceService.execute(adminId, new CreatePlaceRequest(officeName, floor))
                            .getPlaceId();
                    return placeRepository.getReferenceById(placeId);
                });
    }

    private void validateRequest(Long teacherId, UpdateTeacherRequest request) {
        if (teacherId <= 0) {
            throw invalidField("teacherId", "선생님 ID는 양의 정수로 입력해 주세요.");
        }
        if (!request.isNameSpecified() && !request.isSubjectIdSpecified()
                && !request.isFloorSpecified() && !request.isOfficeNameSpecified()) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "수정할 정보를 입력해 주세요.");
        }
        if (request.isNameSpecified() && request.getName() == null) {
            throw invalidField("name", "선생님 이름을 입력해 주세요.");
        }
        if (request.getSubjectId() != null && request.getSubjectId() <= 0) {
            throw invalidField("subjectId", "과목 ID는 양의 정수로 입력해 주세요.");
        }
        String locationMessage = "층과 교무실 이름을 함께 입력하거나 함께 비워 주세요.";
        if (request.isFloorSpecified() != request.isOfficeNameSpecified()) {
            throw invalidField(request.isFloorSpecified() ? "officeName" : "floor", locationMessage);
        }
        if ((request.getFloor() == null) != (request.getOfficeName() == null)) {
            throw invalidField(request.getFloor() == null ? "floor" : "officeName", locationMessage);
        }
    }

    private BusinessException invalidField(String field, String message) {
        ErrorCode code = ErrorCode.VALIDATION_FAILED;
        return new BusinessException(code, code.getMessage(), List.of(new FieldErrorDetail(field, message)));
    }
}
