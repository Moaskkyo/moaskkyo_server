package com.moaskkyo.server.domain.place.domain.repository;

import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.school.domain.School;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaceRepository extends JpaRepository<Place, Long> {

    List<Place> findAllBySchoolSchoolIdOrderByPlaceIdAsc(Long schoolId);

    Optional<Place> findByPlaceIdAndSchool(Long placeId, School school);

    boolean existsBySchoolAndFloorAndName(School school, int floor, String name);

    boolean existsBySchoolAndFloorAndNameAndPlaceIdNot(School school, int floor, String name, Long placeId);

    boolean existsBySchoolSchoolIdAndFloor(Long schoolId, int floor);

    Optional<Place> findBySchoolAndFloorAndName(School school, int floor, String name);
}
