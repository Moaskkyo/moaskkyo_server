package com.moaskkyo.server.domain.teacher.domain;

import com.moaskkyo.server.domain.place.domain.Place;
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
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "teacher")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Teacher {

    public static final int NAME_MAX_LENGTH = 255;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "teacher_id")
    private Long teacherId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "place_id")
    private Place place;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    // 원래 이름은 관리자 편집에 사용하고, 화면 표시에는 getDisplayName()을 사용한다.
    @Getter(AccessLevel.NONE)
    @Column(name = "name", nullable = false, length = NAME_MAX_LENGTH)
    private String name;

    // 동명이인을 구분하는 접미사(A~Z). 중복이 없으면 비어 있다.
    @Column(name = "suffix", length = 1)
    private String suffix;

    @Builder
    private Teacher(School school, String name, String suffix, Subject subject, Place place) {
        this.school = school;
        this.name = name;
        this.suffix = suffix;
        this.subject = subject;
        this.place = place;
    }

    public String getOriginalName() {
        return name;
    }

    public void assignSuffix(char suffix) {
        this.suffix = String.valueOf(suffix);
    }

    public void clearSuffix() {
        this.suffix = null;
    }

    public void rename(String name, String suffix) {
        this.name = name;
        this.suffix = suffix;
    }

    public void changeSubject(Subject subject) {
        this.subject = subject;
    }

    public void changePlace(Place place) {
        this.place = place;
    }

    public String getDisplayName() {
        return suffix == null ? name : name + suffix;
    }
}
