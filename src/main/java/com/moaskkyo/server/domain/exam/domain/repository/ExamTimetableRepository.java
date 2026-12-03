package com.moaskkyo.server.domain.exam.domain.repository;

import com.moaskkyo.server.domain.exam.domain.ExamTimetable;
import com.moaskkyo.server.domain.exam.domain.ExamType;
import com.moaskkyo.server.domain.school.domain.School;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExamTimetableRepository extends JpaRepository<ExamTimetable, Long> {

    // classNumber가 null이면 학년 전체 반을 조회한다.
    @Query("""
            select e from ExamTimetable e left join fetch e.subject
            where e.school.schoolId = :schoolId and e.schoolYear = :schoolYear and e.semester = :semester
              and e.type = :type and e.grade = :grade
              and (:classNumber is null or e.classNumber = :classNumber)
            order by e.date, e.period, e.classNumber
            """)
    List<ExamTimetable> findAllByExam(@Param("schoolId") Long schoolId, @Param("schoolYear") int schoolYear,
            @Param("semester") int semester, @Param("type") ExamType type, @Param("grade") int grade,
            @Param("classNumber") Integer classNumber);

    @Query("""
            select e from ExamTimetable e left join fetch e.subject
            where e.school.schoolId = :schoolId and e.schoolYear = :schoolYear
              and e.grade = :grade and e.classNumber = :classNumber
            order by e.date, e.period
            """)
    List<ExamTimetable> findAllByClass(@Param("schoolId") Long schoolId, @Param("schoolYear") int schoolYear,
            @Param("grade") int grade, @Param("classNumber") int classNumber);

    @Modifying
    @Query("""
            delete from ExamTimetable e
            where e.school = :school and e.schoolYear = :schoolYear and e.semester = :semester
              and e.type = :type and e.grade = :grade and e.classNumber in :classNumbers
            """)
    void deleteAllByExamAndClasses(@Param("school") School school, @Param("schoolYear") int schoolYear,
            @Param("semester") int semester, @Param("type") ExamType type, @Param("grade") int grade,
            @Param("classNumbers") Collection<Integer> classNumbers);

    // classNumber가 null이면 학년 전체 반을 지운다.
    @Modifying
    @Query("""
            delete from ExamTimetable e
            where e.school.schoolId = :schoolId and e.schoolYear = :schoolYear and e.semester = :semester
              and e.type = :type and e.grade = :grade
              and (:classNumber is null or e.classNumber = :classNumber)
            """)
    int deleteAllByExam(@Param("schoolId") Long schoolId, @Param("schoolYear") int schoolYear,
            @Param("semester") int semester, @Param("type") ExamType type, @Param("grade") int grade,
            @Param("classNumber") Integer classNumber);
}
