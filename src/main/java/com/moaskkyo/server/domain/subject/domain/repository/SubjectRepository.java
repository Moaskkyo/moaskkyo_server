package com.moaskkyo.server.domain.subject.domain.repository;

import com.moaskkyo.server.domain.subject.domain.Subject;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    List<Subject> findBySchoolSchoolIdOrderBySubjectIdAsc(Long schoolId);

    Optional<Subject> findBySubjectIdAndSchoolSchoolId(Long subjectId, Long schoolId);
}
