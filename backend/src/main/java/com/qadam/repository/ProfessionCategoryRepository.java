package com.qadam.repository;

import com.qadam.entity.ProfessionCategory;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfessionCategoryRepository extends JpaRepository<ProfessionCategory, Long> {

    Optional<ProfessionCategory> findByCode(String code);
}
