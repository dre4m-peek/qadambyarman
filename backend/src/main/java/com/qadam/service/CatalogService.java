package com.qadam.service;

import com.qadam.dto.SubjectDtos;
import com.qadam.engine.Model.ProfessionProfile;
import com.qadam.engine.SimilarityEngine;
import com.qadam.engine.SubjectMatcher;
import com.qadam.dto.CatalogDtos.CategoryDto;
import com.qadam.dto.CatalogDtos.DomainWeightDto;
import com.qadam.dto.CatalogDtos.PageDto;
import com.qadam.dto.CatalogDtos.ProfessionCard;
import com.qadam.dto.CatalogDtos.ProfessionDetail;
import com.qadam.dto.CatalogDtos.SimilarDto;
import com.qadam.dto.CatalogDtos.ProgramDto;
import com.qadam.dto.CatalogDtos.UniversityCard;
import com.qadam.dto.CatalogDtos.UniversityDetail;
import com.qadam.engine.CareerDomain;
import com.qadam.entity.DemandLevel;
import com.qadam.entity.Profession;
import com.qadam.entity.University;
import com.qadam.exception.ApiException;
import com.qadam.repository.ProfessionCategoryRepository;
import com.qadam.repository.ProfessionRepository;
import com.qadam.repository.UniversityRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Public read-only catalog: professions and universities. */
@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final ProfessionRepository professions;
    private final ProfessionCategoryRepository categories;
    private final UniversityRepository universities;

    public CatalogService(ProfessionRepository professions, ProfessionCategoryRepository categories,
                          UniversityRepository universities) {
        this.professions = professions;
        this.categories = categories;
        this.universities = universities;
    }

    public List<CategoryDto> categories(String lang) {
        return categories.findAll(Sort.by("id")).stream()
                .map(c -> new CategoryDto(c.getCode(), LangUtil.pick(lang, c.getNameKk(), c.getNameRu())))
                .toList();
    }

    /** Search + filters + sorting + pagination. All values are bound parameters: no SQL injection possible. */
    public PageDto<ProfessionCard> listProfessions(String q, String category, String demand, Integer minSalary,
                                                   Integer educationRank, String sort,
                                                   int page, int size, String lang) {
        Sort order = switch (sort == null ? "" : sort) {
            case "name" -> Sort.by("ru".equals(LangUtil.normalize(lang)) ? "nameRu" : "nameKk");
            case "salary" -> Sort.by(Sort.Order.desc("salaryMax"), Sort.Order.asc("nameKk"));
            default -> Sort.by(Sort.Order.desc("popular"), Sort.Order.asc("nameKk"));
        };
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), order.and(Sort.by("id")));
        Page<Profession> result = professions.findAll(filter(q, category, demand, minSalary, educationRank), pageable);
        List<ProfessionCard> content = result.getContent().stream().map(p -> Mapper.professionCard(p, lang)).toList();
        return new PageDto<>(content, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    /**
     * minSalary: only professions whose upper salary is at least this many tenge per month.
     * educationRank: 0 school, 1 college, 2 bachelor, 3 master/long study (exact match).
     */
    private static Specification<Profession> filter(String q, String category, String demand,
                                                    Integer minSalary, Integer educationRank) {
        return (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.isTrue(root.get("active")));
            if (q != null && !q.isBlank()) {
                String like = "%" + q.trim().toLowerCase(Locale.ROOT)
                        .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
                ps.add(cb.or(
                        cb.like(cb.lower(root.get("nameKk")), like, '\\'),
                        cb.like(cb.lower(root.get("nameRu")), like, '\\'),
                        cb.like(cb.lower(root.get("shortKk")), like, '\\'),
                        cb.like(cb.lower(root.get("shortRu")), like, '\\'),
                        cb.like(cb.lower(root.get("skillsKk")), like, '\\'),
                        cb.like(cb.lower(root.get("skillsRu")), like, '\\')));
            }
            if (category != null && !category.isBlank()) {
                ps.add(cb.equal(root.get("category").get("code"), category));
            }
            if (demand != null && !demand.isBlank()) {
                try {
                    ps.add(cb.equal(root.get("demandLevel"), DemandLevel.valueOf(demand)));
                } catch (IllegalArgumentException e) {
                    throw ApiException.badRequest("Unknown demand level");
                }
            }
            if (minSalary != null && minSalary > 0) {
                ps.add(cb.greaterThanOrEqualTo(root.get("salaryMax"), minSalary));
            }
            if (educationRank != null) {
                ps.add(cb.equal(root.get("entryEducationRank"), educationRank));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };
    }

    public ProfessionDetail professionDetail(Long id, String lang) {
        Profession p = professions.findById(id).filter(Profession::isActive)
                .orElseThrow(() -> ApiException.notFound("Profession not found"));
        List<DomainWeightDto> domains = new ArrayList<>();
        p.getDomains().forEach((code, weight) -> {
            CareerDomain d = Mapper.domain(code);
            if (d != null) {
                domains.add(new DomainWeightDto(code, d.displayName(lang), weight.doubleValue()));
            }
        });
        domains.sort(Comparator.comparingDouble(DomainWeightDto::weight).reversed());

        // "Relevant university programs": universities that have a program in the same category.
        List<UniversityCard> related = universities.findAllActiveWithPrograms().stream()
                .filter(u -> u.getPrograms().stream()
                        .anyMatch(pr -> pr.getCategory().getId().equals(p.getCategory().getId())))
                .limit(6)
                .map(u -> Mapper.universityCard(u, lang))
                .toList();

        List<SubjectDtos.SubjectDto> entSubjects = SubjectMatcher.subjectsFor(Mapper.profile(p), 3).stream()
                .map(s -> new SubjectDtos.SubjectDto(s.name(), s.displayName(lang)))
                .toList();

        // "Similar professions": the Java SimilarityEngine compares the 10 area weights of all active professions.
        List<Profession> active = professions.findAll().stream().filter(Profession::isActive).toList();
        Map<Long, Profession> byId = new HashMap<>();
        active.forEach(x -> byId.put(x.getId(), x));
        List<ProfessionProfile> profiles = active.stream().map(Mapper::profile).toList();
        List<SimilarDto> similar = SimilarityEngine.similar(Mapper.profile(p), profiles, 4).stream()
                .map(s -> new SimilarDto(Mapper.professionCard(byId.get(s.professionId()), lang), s.similarity(),
                        s.sharedDomains().stream().map(d -> d.displayName(lang)).toList()))
                .toList();

        return new ProfessionDetail(Mapper.professionCard(p, lang),
                LangUtil.pick(lang, p.getDescriptionKk(), p.getDescriptionRu()),
                Mapper.splitList(LangUtil.pick(lang, p.getChallengesKk(), p.getChallengesRu())),
                LangUtil.pick(lang, p.getLearningKk(), p.getLearningRu()),
                p.getEntryEducationRank(), domains, related, entSubjects, similar);
    }

    // ------------------------------------------------------------------------ universities

    /** Universities are few (about 10), so filtering in memory is simpler than a dynamic query. */
    public List<UniversityCard> listUniversities(String q, String city, String category, String type,
                                                 boolean dormitory, boolean military, String lang) {
        String needle = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        return universities.findAllActiveWithPrograms().stream()
                .filter(u -> type == null || type.isBlank() || u.getInstitutionType().equalsIgnoreCase(type))
                .filter(u -> !dormitory || Boolean.TRUE.equals(u.getHasDormitory()))
                .filter(u -> !military || Boolean.TRUE.equals(u.getHasMilitaryDepartment()))
                .filter(u -> city == null || city.isBlank() || u.getCityCode().equals(city))
                .filter(u -> category == null || category.isBlank()
                        || u.getPrograms().stream().anyMatch(pr -> pr.getCategory().getCode().equals(category)))
                .filter(u -> needle.isEmpty()
                        || u.getNameKk().toLowerCase(Locale.ROOT).contains(needle)
                        || u.getNameRu().toLowerCase(Locale.ROOT).contains(needle)
                        || u.getPrograms().stream().anyMatch(pr ->
                                pr.getNameKk().toLowerCase(Locale.ROOT).contains(needle)
                                        || pr.getNameRu().toLowerCase(Locale.ROOT).contains(needle)))
                .map(u -> Mapper.universityCard(u, lang))
                .toList();
    }

    /** City code -> display name, for the filter drop-down. */
    public List<CategoryDto> universityCities(String lang) {
        Map<String, String> cities = new LinkedHashMap<>();
        for (University u : universities.findAllActiveWithPrograms()) {
            cities.putIfAbsent(u.getCityCode(), LangUtil.pick(lang, u.getCityKk(), u.getCityRu()));
        }
        return cities.entrySet().stream().map(e -> new CategoryDto(e.getKey(), e.getValue())).toList();
    }

    public UniversityDetail universityDetail(Long id, String lang) {
        University u = universities.findActiveWithPrograms(id)
                .orElseThrow(() -> ApiException.notFound("University not found"));
        List<ProgramDto> programs = u.getPrograms().stream()
                .map(pr -> new ProgramDto(LangUtil.pick(lang, pr.getNameKk(), pr.getNameRu()),
                        pr.getCategory().getCode(),
                        LangUtil.pick(lang, pr.getCategory().getNameKk(), pr.getCategory().getNameRu())))
                .toList();
        return new UniversityDetail(Mapper.universityCard(u, lang),
                LangUtil.pick(lang, u.getAdmissionKk(), u.getAdmissionRu()), programs);
    }
}
