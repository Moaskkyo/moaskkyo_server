package com.moaskkyo.server.domain.supervisor.domain;

import com.moaskkyo.server.domain.teacher.domain.Teacher;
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
@Table(name = "supervisor")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Supervisor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "supervisor_id")
    private Long supervisorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "floor", nullable = false)
    private int floor;

    @Builder
    private Supervisor(Teacher teacher, LocalDate date, int floor) {
        this.teacher = teacher;
        this.date = date;
        this.floor = floor;
    }
}
