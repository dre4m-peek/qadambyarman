package com.qadam.service;

import com.qadam.dto.OtherDtos.AdminStats;
import com.qadam.dto.OtherDtos.AdminUser;
import com.qadam.dto.OtherDtos.ProfessionAdminDto;
import com.qadam.dto.OtherDtos.ProfessionRequest;
import com.qadam.dto.OtherDtos.TopProfession;
import com.qadam.entity.DemandLevel;
import com.qadam.entity.Profession;
import com.qadam.entity.ProfessionCategory;
import com.qadam.entity.User;
import com.qadam.exception.ApiException;
import com.qadam.repository.AssessmentResultRepository;
import com.qadam.repository.FavoriteRepository;
import com.qadam.repository.ProfessionCategoryRepository;
import com.qadam.repository.ProfessionRepository;
import com.qadam.repository.RecommendationRowRepository;
import com.qadam.repository.UniversityRepository;
import com.qadam.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Basic administration. The URL rule "/api/admin/**" needs ROLE_ADMIN (see SecurityConfig). */
@Service
public class AdminService {

    private final UserRepository users;
    private final ProfessionRepository professions;
    private final ProfessionCategoryRepository categories;
    private final UniversityRepository universities;
    private final AssessmentResultRepository results;
    private final FavoriteRepository favorites;
    private final RecommendationRowRepository recommendations;

    public AdminService(UserRepository users, ProfessionRepository professions,
                        ProfessionCategoryRepository categories, UniversityRepository universities,
                        AssessmentResultRepository results, FavoriteRepository favorites,
                        RecommendationRowRepository recommendations) {
        this.users = users;
        this.professions = professions;
        this.categories = categories;
        this.universities = universities;
        this.results = results;
        this.favorites = favorites;
        this.recommendations = recommendations;
    }

    @Transactional(readOnly = true)
    public AdminStats stats(String lang) {
        List<TopProfession> top = new ArrayList<>();
        for (Object[] row : recommendations.topProfessions(PageRequest.of(0, 5))) {
            professions.findById((Long) row[0]).ifPresent(p -> top.add(new TopProfession(
                    LangUtil.pick(lang, p.getNameKk(), p.getNameRu()), (Long) row[1])));
        }
        return new AdminStats(users.count(), professions.count(), universities.count(),
                results.count(), favorites.count(), top);
    }

    @Transactional(readOnly = true)
    public List<AdminUser> users() {
        return users.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .map(u -> new AdminUser(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(),
                        u.getRole(), u.isEnabled(), u.getCreatedAt()))
                .toList();
    }

    @Transactional
    public void setEnabled(Long adminId, Long userId, boolean enabled) {
        if (adminId.equals(userId) && !enabled) {
            throw ApiException.badRequest("You cannot disable your own account");
        }
        User u = users.findById(userId).orElseThrow(() -> ApiException.notFound("User not found"));
        u.setEnabled(enabled);
    }

    // ------------------------------------------------------------------ professions CRUD

    @Transactional(readOnly = true)
    public ProfessionAdminDto profession(Long id) {
        Profession p = professions.findById(id).orElseThrow(() -> ApiException.notFound("Profession not found"));
        Map<String, Double> domains = new LinkedHashMap<>();
        p.getDomains().forEach((k, v) -> domains.put(k, v.doubleValue()));
        return new ProfessionAdminDto(p.getId(), new ProfessionRequest(p.getSlug(), p.getCategory().getCode(),
                p.getNameKk(), p.getNameRu(), p.getShortKk(), p.getShortRu(), p.getDescriptionKk(),
                p.getDescriptionRu(), p.getSkillsKk(), p.getSkillsRu(), p.getChallengesKk(), p.getChallengesRu(),
                p.getLearningKk(), p.getLearningRu(), p.getSalaryMin(), p.getSalaryMax(), p.getDemandLevel().name(),
                p.getEntryEducationRank(), p.isPopular(), p.isActive(), domains));
    }

    @Transactional
    public Long createProfession(ProfessionRequest r) {
        if (professions.existsBySlug(r.slug())) {
            throw ApiException.conflict("SLUG_TAKEN", "A profession with this slug already exists");
        }
        Profession p = new Profession(r.slug());
        apply(p, r);
        return professions.save(p).getId();
    }

    @Transactional
    public void updateProfession(Long id, ProfessionRequest r) {
        Profession p = professions.findById(id).orElseThrow(() -> ApiException.notFound("Profession not found"));
        if (!p.getSlug().equals(r.slug()) && professions.existsBySlug(r.slug())) {
            throw ApiException.conflict("SLUG_TAKEN", "A profession with this slug already exists");
        }
        p.setSlug(r.slug());
        apply(p, r);
    }

    /** Deleting also removes its recommendations and favorites (ON DELETE CASCADE in the database). */
    @Transactional
    public void deleteProfession(Long id) {
        if (!professions.existsById(id)) {
            throw ApiException.notFound("Profession not found");
        }
        professions.deleteById(id);
    }

    private void apply(Profession p, ProfessionRequest r) {
        ProfessionCategory category = categories.findByCode(r.categoryCode())
                .orElseThrow(() -> ApiException.invalidField("categoryCode", "UNKNOWN", "Unknown category"));
        DemandLevel demand;
        try {
            demand = DemandLevel.valueOf(r.demandLevel());
        } catch (IllegalArgumentException e) {
            throw ApiException.invalidField("demandLevel", "UNKNOWN", "Unknown demand level");
        }
        if (r.salaryMin() != null && r.salaryMax() != null && r.salaryMin() > r.salaryMax()) {
            throw ApiException.invalidField("salaryMin", "RANGE", "Minimum salary is larger than maximum");
        }
        Map<String, BigDecimal> domains = new LinkedHashMap<>();
        for (Map.Entry<String, Double> e : r.domains().entrySet()) {
            if (Mapper.domain(e.getKey()) == null) {
                throw ApiException.invalidField("domains", "UNKNOWN", "Unknown domain " + e.getKey());
            }
            domains.put(e.getKey(), BigDecimal.valueOf(e.getValue()).setScale(2, RoundingMode.HALF_UP));
        }
        p.setCategory(category);
        p.setNameKk(r.nameKk().trim()); p.setNameRu(r.nameRu().trim());
        p.setShortKk(r.shortKk().trim()); p.setShortRu(r.shortRu().trim());
        p.setDescriptionKk(r.descriptionKk().trim()); p.setDescriptionRu(r.descriptionRu().trim());
        p.setSkillsKk(r.skillsKk().trim()); p.setSkillsRu(r.skillsRu().trim());
        p.setChallengesKk(r.challengesKk().trim()); p.setChallengesRu(r.challengesRu().trim());
        p.setLearningKk(r.learningKk().trim()); p.setLearningRu(r.learningRu().trim());
        p.setSalaryMin(r.salaryMin()); p.setSalaryMax(r.salaryMax());
        p.setDemandLevel(demand);
        p.setEntryEducationRank(r.educationRank());
        p.setPopular(r.popular()); p.setActive(r.active());
        p.setDataIsSample(false);
        p.getDomains().clear();
        p.getDomains().putAll(domains);
    }
}
