package com.qadam.repository;

import com.qadam.entity.Classroom;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassroomRepository extends JpaRepository<Classroom, Long> {

    List<Classroom> findByTeacherIdOrderByCreatedAtDesc(Long teacherId);

    /** The teacher id is part of the query: a teacher can never open somebody else's class by guessing an id. */
    Optional<Classroom> findByIdAndTeacherId(Long id, Long teacherId);

    Optional<Classroom> findByJoinCode(String joinCode);

    boolean existsByJoinCode(String joinCode);

    List<Classroom> findByMembersIdOrderByCreatedAtDesc(Long userId);
}
