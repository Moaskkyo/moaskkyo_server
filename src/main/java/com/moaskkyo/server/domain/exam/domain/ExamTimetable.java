package com.moaskkyo.server.domain.exam.domain;

import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.subject.domain.Subject;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

// 시험 시간표 한 칸(반 · 날짜 · 교시).
@Getter
@Entity
@Table(name = "exam_table", uniqueConstraints = @UniqueConstraint(name = "uk_exam_table_slot",
        columnNames = {"school_id", "school_year", "semester", "type", "grade", "class", "date", "period"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExamTimetable {

    // 비어 있는 교시의 과목 이름
    public static final String EMPTY_SUBJECT_NAME = "자습";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "exam_table_id")
    private Long examTableId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    @Column(name = "school_year", nullable = false)
    private int schoolYear;

    @Column(name = "semester", nullable = false)
    private int semester;

    // MySQL enum 타입 대신 문자열 컬럼으로 둔다. (값이 늘어도 ddl-auto=update로 그대로 쓸 수 있게)
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, columnDefinition = "varchar(20)")
    private ExamType type;

    @Column(name = "grade", nullable = false)
    private int grade;

    @Column(name = "class", nullable = false)
    private int classNumber;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "period", nullable = false)
    private int period;

    // 비어 있으면 자습
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @Builder
    private ExamTimetable(School school, int schoolYear, int semester, ExamType type, int grade,
            int classNumber, LocalDate date, int period, Subject subject) {
        this.school = school;
        this.schoolYear = schoolYear;
        this.semester = semester;
        this.type = type;
        this.grade = grade;
        this.classNumber = classNumber;
        this.date = date;
        this.period = period;
        this.subject = subject;
    }

    public String getSubjectName() {
        return subject == null ? EMPTY_SUBJECT_NAME : subject.getName();
    }
}
