package com.qadam.repository;

import com.qadam.entity.AssessmentResult;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssessmentResultRepository extends JpaRepository<AssessmentResult, Long> {

    List<AssessmentResult> findByUserIdOrderByCreatedAtDesc(Long userId);

    /** The user id is part of the query: nobody can open another person's result by guessing an id. */
    Optional<AssessmentResult> findByIdAndUserId(Long id, Long userId);
}
