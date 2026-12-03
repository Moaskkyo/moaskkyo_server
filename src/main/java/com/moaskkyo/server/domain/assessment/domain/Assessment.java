package com.moaskkyo.server.domain.assessment.domain;

import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.subject.domain.Subject;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "assessment")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Assessment {

    public static final int TITLE_MAX_LENGTH = 255;
    public static final int CONTENT_MAX_LENGTH = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "assessment_id")
    private Long assessmentId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(name = "school_year", nullable = false)
    private int schoolYear;

    @Column(name = "grade", nullable = false)
    private int grade;

    @Column(name = "title", nullable = false, length = TITLE_MAX_LENGTH)
    private String title;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    // 관리자가 작성하는 상세 내용. 없을 수 있다.
    @Column(name = "content", length = CONTENT_MAX_LENGTH)
    private String content;

    @Builder
    private Assessment(School school, Subject subject, int schoolYear, int grade,
                       String title, LocalDate startDate, LocalDate endDate, String content) {
        this.school = school;
        this.subject = subject;
        this.schoolYear = schoolYear;
        this.grade = grade;
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
        this.content = content;
    }

    public void update(Subject subject, int schoolYear, int grade, String title,
                       LocalDate startDate, LocalDate endDate, String content) {
        this.subject = subject;
        this.schoolYear = schoolYear;
        this.grade = grade;
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
        this.content = content;
    }
}
