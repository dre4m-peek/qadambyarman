package com.qadam.repository;

import com.qadam.entity.Favorite;
import com.qadam.entity.FavoriteType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Favorite> findByUserIdAndProfessionId(Long userId, Long professionId);

    Optional<Favorite> findByUserIdAndUniversityId(Long userId, Long universityId);

    long countByUserIdAndType(Long userId, FavoriteType type);
}
