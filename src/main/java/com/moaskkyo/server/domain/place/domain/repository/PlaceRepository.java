package com.moaskkyo.server.domain.place.domain.repository;

import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.place.domain.PlaceType;
import com.moaskkyo.server.domain.school.domain.School;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaceRepository extends JpaRepository<Place, Long> {

    Optional<Place> findByPlaceIdAndSchoolAndType(Long placeId, School school, PlaceType type);

    boolean existsBySchoolAndTypeAndFloorAndName(School school, PlaceType type, int floor, String name);

    boolean existsBySchoolSchoolIdAndTypeAndFloor(Long schoolId, PlaceType type, int floor);

    Optional<Place> findBySchoolAndTypeAndFloorAndName(School school, PlaceType type, int floor, String name);
}
