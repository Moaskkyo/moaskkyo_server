package com.moaskkyo.server.domain.exam.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.exam.domain.ExamTimetable;
import com.moaskkyo.server.domain.exam.domain.repository.ExamTimetableRepository;
import com.moaskkyo.server.domain.exam.presentation.dto.request.UpdateExamTimetableRequest;
import com.moaskkyo.server.domain.exam.presentation.dto.response.UpdateExamTimetableResponse;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.school.domain.repository.SchoolRepository;
import com.moaskkyo.server.domain.subject.domain.Subject;
import com.moaskkyo.server.domain.subject.domain.repository.SubjectRepository;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateExamTimetableService {

    private final AdminRepository adminRepository;
    private final SchoolRepository schoolRepository;
    private final SubjectRepository subjectRepository;
    private final ExamTimetableRepository examTimetableRepository;

    // 선택한 반들의 해당 시험 시간표를 지우고, 받은 시간표를 반마다 똑같이 다시 저장한다.
    @Transactional
    public UpdateExamTimetableResponse execute(Long adminId, UpdateExamTimetableRequest request) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));

        List<UpdateExamTimetableRequest.Slot> slots = request.getSlots();
        long distinctSlotCount = slots.stream()
                .map(slot -> slot.getDate() + "_" + slot.getPeriod())
                .distinct()
                .count();
        if (distinctSlotCount != slots.size()) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED);
        }

        // 같은 학교의 저장 요청이 동시에 들어와도 지우고 다시 넣는 과정이 섞이지 않도록 학교 단위로 잠근다.
        School school = schoolRepository.findByIdForUpdate(schoolId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));

        Set<Long> subjectIds = slots.stream()
                .map(UpdateExamTimetableRequest.Slot::getSubjectId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, Subject> subjects = subjectRepository.findAllById(subjectIds).stream()
                .filter(subject -> subject.getSchool().getSchoolId().equals(schoolId))
                .collect(Collectors.toMap(Subject::getSubjectId, Function.identity()));
        if (subjects.size() != subjectIds.size()) {
            throw new BusinessException(ErrorCode.SUBJECT_NOT_FOUND);
        }

        Set<Integer> classNumbers = Set.copyOf(request.getClassNumbers());
        examTimetableRepository.deleteAllByExamAndClasses(school, request.getSchoolYear(), request.getSemester(),
                request.getType(), request.getGrade(), classNumbers);

        List<ExamTimetable> examTimetables = new ArrayList<>();
        for (int classNumber : classNumbers) {
            for (UpdateExamTimetableRequest.Slot slot : slots) {
                examTimetables.add(ExamTimetable.builder()
                        .school(school)
                        .schoolYear(request.getSchoolYear())
                        .semester(request.getSemester())
                        .type(request.getType())
                        .grade(request.getGrade())
                        .classNumber(classNumber)
                        .date(slot.getDate())
                        .period(slot.getPeriod())
                        .subject(slot.getSubjectId() == null ? null : subjects.get(slot.getSubjectId()))
                        .build());
            }
        }
        examTimetableRepository.saveAll(examTimetables);

        return UpdateExamTimetableResponse.builder()
                .savedClassCount(classNumbers.size())
                .build();
    }
}
