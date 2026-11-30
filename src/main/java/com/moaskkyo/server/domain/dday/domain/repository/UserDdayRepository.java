package com.moaskkyo.server.domain.dday.domain.repository;

import com.moaskkyo.server.domain.dday.domain.UserDday;
import com.moaskkyo.server.domain.user.domain.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserDdayRepository extends JpaRepository<UserDday, Long> {

    boolean existsByUserAndTitleAndTargetDate(User user, String title, LocalDate targetDate);

    // 남의 D-day를 지우지 못하도록 본인 것만 찾는다.
    Optional<UserDday> findByUserDdayIdAndUser(Long userDdayId, User user);

    // 날짜가 지난 D-day는 아직 지워지지 않았을 수 있어 조회에서도 걸러낸다.
    @Query("select d from UserDday d where d.user = :user and d.targetDate >= :fromDate "
            + "order by d.targetDate asc, d.userDdayId asc")
    List<UserDday> findAllByUserFrom(@Param("user") User user, @Param("fromDate") LocalDate fromDate);
}
