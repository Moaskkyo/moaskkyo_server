package com.moaskkyo.server.domain.exam;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.exam.presentation.dto.request.UpdateExamTimetableRequest;
import com.moaskkyo.server.domain.exam.presentation.dto.response.UpdateExamTimetableResponse;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.time.LocalDate;
import java.util.HashSet;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateExamTimetableService {
    private final AdminRepository admins;
    private final JdbcClient jdbc;

    private record Period(LocalDate date, int period) {}

    @Transactional
    public UpdateExamTimetableResponse execute(long adminId, UpdateExamTimetableRequest request) {
        long school = admins.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        var classes = new HashSet<>(request.getClassNumbers());
        var periods = new HashSet<Period>();
        var subjects = new HashSet<Long>();
        for (var slot : request.getSlots()) {
            if (!periods.add(new Period(slot.getDate(), slot.getPeriod()))) {
                throw new BusinessException(ErrorCode.VALIDATION_FAILED);
            }
            if (slot.getSubjectId() != null) subjects.add(slot.getSubjectId());
        }
        // Serialize overlapping single-class and grade-wide replacements, including first saves.
        jdbc.sql("SELECT school_id FROM school WHERE school_id = ? FOR UPDATE")
                .param(school).query(Long.class).single();
        if (!subjects.isEmpty() && jdbc.sql("""
                SELECT COUNT(*) FROM subject WHERE school_id = :school AND subject_id IN (:ids)
                """).param("school", school).param("ids", subjects).query(Long.class).single() != subjects.size()) {
            throw new BusinessException(ErrorCode.SUBJECT_NOT_FOUND);
        }
        jdbc.sql("""
                DELETE FROM exam_table WHERE school_id = :school AND school_year = :year
                AND semester = :semester AND type = :type AND grade = :grade AND class IN (:classes)
                """).param("school", school).param("year", request.getSchoolYear())
                .param("semester", request.getSemester()).param("type", request.getType())
                .param("grade", request.getGrade()).param("classes", classes).update();
        for (int number : classes) {
            for (var slot : request.getSlots()) {
                jdbc.sql("""
                        INSERT INTO exam_table (school_id, school_year, semester, type, grade, class, date, period, subject_id)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """).params(school, request.getSchoolYear(), request.getSemester(), request.getType(),
                                request.getGrade(), number, slot.getDate(), slot.getPeriod())
                        .param(9, slot.getSubjectId(), java.sql.Types.BIGINT).update();
            }
        }
        return new UpdateExamTimetableResponse(classes.size());
    }
}
