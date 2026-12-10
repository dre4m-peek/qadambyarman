package com.qadam.service;

import com.qadam.dto.CatalogDtos.ProfessionCard;
import com.qadam.dto.CatalogDtos.UniversityCard;
import com.qadam.dto.OtherDtos.FavoriteIds;
import com.qadam.dto.OtherDtos.FavoriteRequest;
import com.qadam.dto.OtherDtos.FavoritesResponse;
import com.qadam.entity.Favorite;
import com.qadam.entity.FavoriteType;
import com.qadam.entity.Profession;
import com.qadam.entity.University;
import com.qadam.entity.User;
import com.qadam.exception.ApiException;
import com.qadam.repository.FavoriteRepository;
import com.qadam.repository.ProfessionRepository;
import com.qadam.repository.UniversityRepository;
import com.qadam.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Saved professions and universities. Every query includes the user id: nobody can touch another person's list. */
@Service
public class FavoriteService {

    private final FavoriteRepository favorites;
    private final ProfessionRepository professions;
    private final UniversityRepository universities;
    private final UserRepository users;

    public FavoriteService(FavoriteRepository favorites, ProfessionRepository professions,
                           UniversityRepository universities, UserRepository users) {
        this.favorites = favorites;
        this.professions = professions;
        this.universities = universities;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public FavoritesResponse list(Long userId, String lang) {
        List<Favorite> all = favorites.findByUserIdOrderByCreatedAtDesc(userId);
        List<ProfessionCard> p = all.stream().filter(f -> f.getType() == FavoriteType.PROFESSION)
                .map(f -> Mapper.professionCard(f.getProfession(), lang)).toList();
        List<UniversityCard> u = all.stream().filter(f -> f.getType() == FavoriteType.UNIVERSITY)
                .map(f -> Mapper.universityCard(f.getUniversity(), lang)).toList();
        return new FavoritesResponse(p, u);
    }

    /** Only ids: lets the catalog pages draw the filled/empty heart without loading everything. */
    @Transactional(readOnly = true)
    public FavoriteIds ids(Long userId) {
        List<Favorite> all = favorites.findByUserIdOrderByCreatedAtDesc(userId);
        return new FavoriteIds(
                all.stream().filter(f -> f.getType() == FavoriteType.PROFESSION).map(f -> f.getProfession().getId()).toList(),
                all.stream().filter(f -> f.getType() == FavoriteType.UNIVERSITY).map(f -> f.getUniversity().getId()).toList());
    }

    /** Adding something that is already saved is not an error (the result is the same). */
    @Transactional
    public void add(Long userId, FavoriteRequest r) {
        User user = users.findById(userId).orElseThrow(() -> ApiException.notFound("User not found"));
        if (r.type() == FavoriteType.PROFESSION) {
            Profession p = professions.findById(r.refId()).filter(Profession::isActive)
                    .orElseThrow(() -> ApiException.notFound("Profession not found"));
            if (favorites.findByUserIdAndProfessionId(userId, p.getId()).isEmpty()) {
                favorites.save(Favorite.ofProfession(user, p));
            }
        } else {
            University u = universities.findById(r.refId()).filter(University::isActive)
                    .orElseThrow(() -> ApiException.notFound("University not found"));
            if (favorites.findByUserIdAndUniversityId(userId, u.getId()).isEmpty()) {
                favorites.save(Favorite.ofUniversity(user, u));
            }
        }
    }

    @Transactional
    public void remove(Long userId, FavoriteType type, Long refId) {
        if (type == FavoriteType.PROFESSION) {
            favorites.findByUserIdAndProfessionId(userId, refId).ifPresent(favorites::delete);
        } else {
            favorites.findByUserIdAndUniversityId(userId, refId).ifPresent(favorites::delete);
        }
    }
}
