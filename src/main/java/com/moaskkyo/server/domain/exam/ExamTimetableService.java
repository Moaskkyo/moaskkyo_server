package com.moaskkyo.server.domain.exam;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExamTimetableService {

    private final AdminRepository admins;
    private final JdbcClient jdbc;

    public record Entry(LocalDate date, int period, int grade, int classNumber, Long subjectId, String subjectName) {}

    public List<Entry> timetable(long adminId, int year, int semester, String type, int grade, Integer classNumber) {
        String query = """
                SELECT e.date, e.period, e.grade, e.class AS classNumber,
                       s.subject_id AS subjectId, COALESCE(s.name, '자습') AS subjectName
                FROM exam_table e
                LEFT JOIN subject s ON s.subject_id = e.subject_id AND s.school_id = e.school_id
                WHERE e.school_id = :school AND e.school_year = :year AND e.semester = :semester
                  AND e.type = :type AND e.grade = :grade
                """;
        if (classNumber != null) {
            query += " AND e.class = :classNumber";
        }
        var statement = jdbc.sql(query + " ORDER BY e.date, e.period, e.class")
                .param("school", schoolId(adminId)).param("year", year).param("semester", semester)
                .param("type", type).param("grade", grade);
        if (classNumber != null) {
            statement = statement.param("classNumber", classNumber);
        }
        return statement.query(Entry.class).list();
    }

    private long schoolId(long adminId) {
        return admins.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
    }
}
