package com.moaskkyo.server.domain.teacher.domain.repository;

import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.teacher.domain.Teacher;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    @Modifying
    @Query("update Teacher t set t.place = null where t.place = :place")
    void clearPlace(@Param("place") Place place);

    @Query("select t from Teacher t join fetch t.school where t.teacherId = :teacherId")
    Optional<Teacher> findWithSchoolByTeacherId(@Param("teacherId") Long teacherId);

    Optional<Teacher> findByTeacherIdAndSchool(Long teacherId, School school);

    List<Teacher> findAllBySchoolAndNameOrderByTeacherId(School school, String name);

    // 학생이 보는 위치 조회라 학교 전체를 이름순으로 내린다.
    // 구분 문자가 없는 선생님이 앞에 오도록 suffix를 이름 다음 기준으로 둔다.
    @Query("""
            select t from Teacher t
            left join fetch t.place
            where t.school.schoolId = :schoolId
            order by t.name asc, t.suffix asc, t.teacherId asc
            """)
    List<Teacher> findAllWithPlaceBySchoolId(@Param("schoolId") Long schoolId);

    @Query("""
            select t from Teacher t
            left join fetch t.subject
            left join fetch t.place p
            where t.school.schoolId = :schoolId
              and (:namePrefix is null or locate(:namePrefix, concat(t.name, coalesce(t.suffix, ''))) = 1)
              and (:floor is null or p.floor = :floor)
            order by t.name asc, t.suffix asc, t.teacherId asc
            """)
    List<Teacher> findAllForAdmin(
            @Param("schoolId") Long schoolId,
            @Param("namePrefix") String namePrefix,
            @Param("floor") Integer floor);
}
