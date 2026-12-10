package com.qadam.repository;

import com.qadam.entity.Question;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByActiveTrueOrderBySortOrderAsc();
}
