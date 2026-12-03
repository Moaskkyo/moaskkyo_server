package com.moaskkyo.server.domain.admin.domain.repository;

import com.moaskkyo.server.domain.admin.domain.Admin;
import com.moaskkyo.server.domain.school.domain.School;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    boolean existsByPhoneNumber(String phoneNumber);

    @Query("select a from Admin a join fetch a.school where a.phoneNumber = :phoneNumber")
    Optional<Admin> findWithSchoolByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Admin a where a.adminId = :adminId")
    Optional<Admin> findByIdForUpdate(@Param("adminId") Long adminId);

    @Query("select a.school.schoolId from Admin a where a.adminId = :adminId")
    Optional<Long> findSchoolIdByAdminId(@Param("adminId") Long adminId);

    @Query("select a.school from Admin a where a.adminId = :adminId")
    Optional<School> findSchoolByAdminId(@Param("adminId") Long adminId);
}
