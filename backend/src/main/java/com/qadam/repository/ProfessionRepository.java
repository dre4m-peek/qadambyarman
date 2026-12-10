package com.qadam.repository;

import com.qadam.entity.Profession;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProfessionRepository extends JpaRepository<Profession, Long>, JpaSpecificationExecutor<Profession> {

    List<Profession> findByActiveTrue();

    boolean existsBySlug(String slug);
}
