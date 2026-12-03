package com.moaskkyo.server.domain.supervisor.domain.repository;

import com.moaskkyo.server.domain.supervisor.domain.Supervisor;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SupervisorRepository extends JpaRepository<Supervisor, Long> {

    @Modifying
    @Query("delete from Supervisor s where s.teacher.teacherId = :teacherId")
    void deleteAllByTeacherId(@Param("teacherId") Long teacherId);

    // supervisor 에는 학교가 없어 선생님을 거쳐 소속 학교를 가려낸다.
    @Query("select s from Supervisor s join fetch s.teacher t "
            + "where t.school.schoolId = :schoolId and s.date = :date "
            + "order by s.floor asc, s.supervisorId asc")
    List<Supervisor> findAllWithTeacherBySchoolIdAndDate(@Param("schoolId") Long schoolId,
                                                         @Param("date") LocalDate date);

    @Modifying
    @Query("delete from Supervisor s where s.date = :date and s.floor = :floor "
            + "and s.teacher.teacherId in (select t.teacherId from Teacher t where t.school.schoolId = :schoolId)")
    void deleteAllBySchoolIdAndDateAndFloor(@Param("schoolId") Long schoolId,
                                            @Param("date") LocalDate date,
                                            @Param("floor") int floor);
}
