package com.moaskkyo.server.domain.assessment.domain.repository;

import com.moaskkyo.server.domain.assessment.domain.Assessment;
import com.moaskkyo.server.domain.assessment.domain.AssessmentClass;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AssessmentClassRepository extends JpaRepository<AssessmentClass, Long> {

    List<AssessmentClass> findAllByAssessmentIn(Collection<Assessment> assessments);

    List<AssessmentClass> findAllByAssessment(Assessment assessment);

    @Modifying(flushAutomatically = true)
    @Query("delete from AssessmentClass ac where ac.assessment = :assessment")
    void deleteAllByAssessment(@Param("assessment") Assessment assessment);
}
