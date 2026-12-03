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
import com.moaskkyo.server.domain.teacher.presentation.dto.request.CreateTeacherRequest;
import com.moaskkyo.server.domain.teacher.presentation.dto.response.CreateTeacherResponse;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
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

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CreateTeacherResponse execute(Long adminId, CreateTeacherRequest request) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        // 같은 학교의 등록 요청은 선생님 조회 전에 잠금을 확보한다.
        School school = schoolRepository.findByIdForUpdate(schoolId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SCHOOL_NOT_FOUND));

        Subject subject = request.getSubjectId() == null ? null
                : subjectRepository.findBySubjectIdAndSchoolSchoolId(request.getSubjectId(), schoolId)
                        .orElseThrow(() -> new BusinessException(ErrorCode.SUBJECT_NOT_FOUND));
        // 교무실은 장소 관리에서 먼저 등록한 것 중에서 고른다.
        Place place = request.getPlaceId() == null ? null
                : placeRepository.findByPlaceIdAndSchool(request.getPlaceId(), school)
                        .orElseThrow(() -> new BusinessException(ErrorCode.PLACE_NOT_FOUND));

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
