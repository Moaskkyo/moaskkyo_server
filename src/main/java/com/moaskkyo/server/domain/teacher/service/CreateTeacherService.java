package com.moaskkyo.server.domain.teacher.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.place.domain.repository.PlaceRepository;
import com.moaskkyo.server.domain.place.presentation.dto.request.CreatePlaceRequest;
import com.moaskkyo.server.domain.place.service.CreatePlaceService;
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
    private final CreatePlaceService createPlaceService;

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
        // 처음 쓰는 층·교무실이면 장소를 새로 만든다. (선생님 수정과 같은 규칙)
        Place place = floor == null ? null
                : placeRepository.findBySchoolAndFloorAndName(school, floor, officeName)
                        .orElseGet(() -> placeRepository.getReferenceById(createPlaceService
                                .execute(adminId, new CreatePlaceRequest(officeName, floor))
                                .getPlaceId()));

        String name = request.getName();
        List<Teacher> sameNameTeachers = teacherRepository.findAllBySchoolAndNameOrderByTeacherId(school, name);
        String suffix = TeacherNameSuffix.assign(sameNameTeachers, request.getConfirmSameName());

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
}
