package com.moaskkyo.server.domain.teacher.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.place.domain.PlaceType;
import com.moaskkyo.server.domain.place.domain.repository.PlaceRepository;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.school.domain.repository.SchoolRepository;
import com.moaskkyo.server.domain.subject.domain.Subject;
import com.moaskkyo.server.domain.subject.domain.repository.SubjectRepository;
import com.moaskkyo.server.domain.teacher.domain.Teacher;
import com.moaskkyo.server.domain.teacher.domain.repository.TeacherRepository;
import com.moaskkyo.server.domain.teacher.presentation.dto.request.CreateTeacherRequest;
import com.moaskkyo.server.domain.teacher.presentation.dto.response.CreateTeacherResponse;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import com.moaskkyo.server.global.error.ErrorResponse.FieldErrorDetail;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateTeacherService {

    private final AdminRepository adminRepository;
    private final SchoolRepository schoolRepository;
    private final SubjectRepository subjectRepository;
    private final PlaceRepository placeRepository;
    private final TeacherRepository teacherRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CreateTeacherResponse execute(Long adminId, CreateTeacherRequest request) {
        Integer floor = request.getFloor();
        String officeName = request.getOfficeName();
        if ((floor == null) != (officeName == null)) {
            ErrorCode code = ErrorCode.VALIDATION_FAILED;
            throw new BusinessException(code, code.getMessage(), List.of(floor == null
                    ? new FieldErrorDetail("floor", "교무실의 층을 입력해 주세요.")
                    : new FieldErrorDetail("officeName", "교무실 이름을 입력해 주세요.")));
        }

        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        // 같은 학교의 등록 요청은 선생님 조회 전에 잠금을 확보한다.
        School school = schoolRepository.findByIdForUpdate(schoolId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SCHOOL_NOT_FOUND));

        Subject subject = request.getSubjectId() == null ? null
                : subjectRepository.findBySubjectIdAndSchoolSchoolId(request.getSubjectId(), schoolId)
                        .orElseThrow(() -> new BusinessException(ErrorCode.SUBJECT_NOT_FOUND));
        Place place = floor == null ? null
                : placeRepository.findBySchoolAndTypeAndFloorAndName(school, PlaceType.TEACHER_OFFICE, floor, officeName)
                        .orElseThrow(() -> new BusinessException(ErrorCode.PLACE_NOT_FOUND));

        String name = request.getName();
        List<Teacher> sameNameTeachers = teacherRepository.findAllBySchoolAndNameOrderByTeacherId(school, name);
        String suffix = null;
        if (!sameNameTeachers.isEmpty()) {
            if (!Boolean.TRUE.equals(request.getConfirmSameName())) {
                throw new BusinessException(ErrorCode.TEACHER_SAME_NAME_EXISTS);
            }
            suffix = assignSuffixes(sameNameTeachers);
        }

        Teacher teacher = teacherRepository.save(Teacher.builder()
                .school(school)
                .name(name)
                .suffix(suffix)
                .subject(subject)
                .place(place)
                .build());

        return CreateTeacherResponse.builder()
                .teacherId(teacher.getTeacherId())
                .name(name)
                .displayName(teacher.getDisplayName())
                .subjectId(subject == null ? null : subject.getSubjectId())
                .placeId(place == null ? null : place.getPlaceId())
                .floor(place == null ? null : place.getFloor())
                .officeName(place == null ? null : place.getName())
                .build();
    }

    private String assignSuffixes(List<Teacher> teachers) {
        char nextSuffix = (char) (teachers.stream()
                .map(Teacher::getSuffix)
                .filter(Objects::nonNull)
                .mapToInt(suffix -> suffix.charAt(0))
                .max()
                .orElse('A' - 1) + 1);
        List<Teacher> teachersWithoutSuffix = teachers.stream()
                .filter(teacher -> teacher.getSuffix() == null)
                .toList();
        if (nextSuffix + teachersWithoutSuffix.size() > 'Z') {
            throw new BusinessException(ErrorCode.TEACHER_SAME_NAME_LIMIT_REACHED);
        }
        for (Teacher teacher : teachersWithoutSuffix) {
            teacher.assignSuffix(nextSuffix++);
        }
        return String.valueOf(nextSuffix);
    }
}
