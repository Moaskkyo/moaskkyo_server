package com.moaskkyo.server.domain.dday.domain;

import com.moaskkyo.server.domain.user.domain.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 학생이 메인 화면에 띄워 둔 개인 D-day.
// 학사일정은 클라이언트가 NEIS에서 직접 받아오므로, 고른 일정의 제목과 날짜만 복사해 둔다.
@Getter
@Entity
@Table(name = "user_dday", uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_dday_user_title_target_date",
                columnNames = {"user_id", "title", "target_date"})
})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserDday {

    public static final int TITLE_MAX_LENGTH = 100;

    // DATE 컬럼이 담을 수 있는 마지막 연도. 이보다 뒤는 저장할 수 없다.
    public static final int TARGET_DATE_MAX_YEAR = 9999;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_dday_id")
    private Long userDdayId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "title", nullable = false, length = TITLE_MAX_LENGTH)
    private String title;

    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;

    @Builder
    private UserDday(User user, String title, LocalDate targetDate) {
        this.user = user;
        this.title = title;
        this.targetDate = targetDate;
    }
}
