package com.moaskkyo.server.domain.calendar.domain;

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
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 학생이 NEIS 학사일정에 남기는 개인 메모. 한 일정(neis_key)에 한 사람당 하나만 둔다.
@Getter
@Entity
@Table(name = "calendar_detail", uniqueConstraints = {
        @UniqueConstraint(name = "uk_calendar_detail_user_neis_key", columnNames = {"user_id", "neis_key"})
})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CalendarDetail {

    public static final int NEIS_KEY_MAX_LENGTH = 255;
    public static final int CONTENT_MAX_LENGTH = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "calendar_detail_id")
    private Long calendarDetailId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "neis_key", nullable = false, length = NEIS_KEY_MAX_LENGTH)
    private String neisKey;

    @Column(name = "content", nullable = false, length = CONTENT_MAX_LENGTH)
    private String content;

    @Builder
    private CalendarDetail(User user, String neisKey, String content) {
        this.user = user;
        this.neisKey = neisKey;
        this.content = content;
    }

    // 메모가 연결된 일정(neis_key)은 바꾸지 않고 내용만 수정한다.
    public void updateContent(String content) {
        this.content = content;
    }
}
