package com.qadam.repository;

import com.qadam.entity.RecommendationRow;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RecommendationRowRepository extends JpaRepository<RecommendationRow, Long> {

    /** [professionId, how many times it was the number 1 recommendation], most frequent first (admin statistics). */
    @Query("select r.profession.id, count(r) from RecommendationRow r where r.rankNo = 1 "
            + "group by r.profession.id order by count(r) desc")
    List<Object[]> topProfessions(Pageable pageable);
}
