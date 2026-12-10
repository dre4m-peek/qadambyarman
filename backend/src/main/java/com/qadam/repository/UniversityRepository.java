package com.qadam.repository;

import com.qadam.entity.University;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UniversityRepository extends JpaRepository<University, Long> {

    /** "left join fetch" loads the programs together with the universities (one query instead of many). */
    @Query("select distinct u from University u left join fetch u.programs where u.active = true order by u.nameRu")
    List<University> findAllActiveWithPrograms();

    @Query("select u from University u left join fetch u.programs where u.id = :id and u.active = true")
    Optional<University> findActiveWithPrograms(@Param("id") Long id);
}
