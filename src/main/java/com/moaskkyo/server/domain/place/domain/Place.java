package com.moaskkyo.server.domain.place.domain;

import com.moaskkyo.server.domain.school.domain.School;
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
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "place", uniqueConstraints = {
        @UniqueConstraint(name = Place.UNIQUE_SCHOOL_TYPE_FLOOR_NAME,
                columnNames = {"school_id", "type", "floor", "name"})
})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Place {

    public static final int NAME_MAX_LENGTH = 255;
    public static final String UNIQUE_SCHOOL_TYPE_FLOOR_NAME = "uk_place_school_type_floor_name";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "place_id")
    private Long placeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    @Column(name = "name", nullable = false, length = NAME_MAX_LENGTH)
    private String name;

    @Column(name = "floor", nullable = false)
    private int floor;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private PlaceType type;

    @Builder
    private Place(School school, String name, int floor, PlaceType type) {
        this.school = school;
        this.name = name;
        this.floor = floor;
        this.type = type;
    }
}
