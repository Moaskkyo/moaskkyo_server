package com.moaskkyo.server.domain.school.domain.repository;

import com.moaskkyo.server.domain.school.domain.School;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SchoolRepository extends JpaRepository<School, Long> {

    Optional<School> findByJoinCode(String joinCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from School s where s.schoolId = :schoolId")
    Optional<School> findByIdForUpdate(@Param("schoolId") Long schoolId);
}
