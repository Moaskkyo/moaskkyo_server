package com.moaskkyo.server.domain.hometime.domain.repository;

import com.moaskkyo.server.domain.hometime.domain.HomeTime;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HomeTimeRepository extends JpaRepository<HomeTime, Long> {

    Optional<HomeTime> findBySchoolSchoolIdAndDate(Long schoolId, LocalDate date);

    Optional<HomeTime> findByHomeTimeIdAndSchoolSchoolId(Long homeTimeId, Long schoolId);

    boolean existsBySchoolSchoolIdAndDate(Long schoolId, LocalDate date);

    List<HomeTime> findAllBySchoolSchoolIdAndDateBetweenOrderByDateAsc(Long schoolId, LocalDate startDate,
            LocalDate endDate);
}
