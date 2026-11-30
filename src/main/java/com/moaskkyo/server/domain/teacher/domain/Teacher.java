package com.moaskkyo.server.domain.teacher.domain;

import com.moaskkyo.server.domain.school.domain.School;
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

    // TODO: Place, Subject 엔티티가 추가되면 ERD대로 place_id, subject_id 연관관계를 넣는다.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "teacher_id")
    private Long teacherId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    // 화면에 보일 이름은 접미사까지 붙인 getDisplayName() 을 쓴다.
    // 접미사가 빠진 이름이 새어 나가지 않도록 getter 를 만들지 않는다.
    @Getter(AccessLevel.NONE)
    @Column(name = "name", nullable = false)
    private String name;

    // 동명이인을 구분하는 접미사(A~Z). 중복이 없으면 비어 있다.
    @Getter(AccessLevel.NONE)
    @Column(name = "suffix", length = 1)
    private String suffix;

    @Builder
    private Teacher(School school, String name, String suffix) {
        this.school = school;
        this.name = name;
        this.suffix = suffix;
    }

    public String getDisplayName() {
        return suffix == null ? name : name + suffix;
    }
}
