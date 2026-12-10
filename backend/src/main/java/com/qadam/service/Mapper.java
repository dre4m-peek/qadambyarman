package com.qadam.service;

import com.qadam.dto.AuthDtos.UserDto;
import com.qadam.dto.CatalogDtos.ProfessionCard;
import com.qadam.dto.CatalogDtos.UniversityCard;
import com.qadam.engine.CareerDomain;
import com.qadam.engine.Model.ProfessionProfile;
import com.qadam.entity.Profession;
import com.qadam.entity.University;
import com.qadam.entity.User;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Converts entities to DTOs (and to the plain objects of the engine). Static helpers, no state. */
public final class Mapper {

    private Mapper() {
    }

    public static UserDto user(User u) {
        return new UserDto(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(), u.getAge(), u.getCity(),
                u.getEducationLevel(), u.getLanguage(), u.getRole(), u.getCreatedAt());
    }

    /** "a, b; c" -> ["a", "b", "c"] */
    public static List<String> splitList(String text) {
        return Arrays.stream(text.split("[,;]")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    public static ProfessionCard professionCard(Profession p, String lang) {
        return new ProfessionCard(p.getId(), p.getSlug(),
                LangUtil.pick(lang, p.getNameKk(), p.getNameRu()),
                LangUtil.pick(lang, p.getShortKk(), p.getShortRu()),
                p.getCategory().getCode(),
                LangUtil.pick(lang, p.getCategory().getNameKk(), p.getCategory().getNameRu()),
                splitList(LangUtil.pick(lang, p.getSkillsKk(), p.getSkillsRu())),
                p.getSalaryMin(), p.getSalaryMax(), p.getDemandLevel().name(),
                p.isPopular(), p.isDataIsSample(), p.getEntryEducationRank());
    }

    /** Distinct study directions (program categories) of a university, in the requested language. */
    public static UniversityCard universityCard(University u, String lang) {
        Set<String> directions = new LinkedHashSet<>();
        u.getPrograms().forEach(pr -> directions.add(
                LangUtil.pick(lang, pr.getCategory().getNameKk(), pr.getCategory().getNameRu())));
        return new UniversityCard(u.getId(), u.getSlug(),
                LangUtil.pick(lang, u.getNameKk(), u.getNameRu()), u.getCityCode(),
                LangUtil.pick(lang, u.getCityKk(), u.getCityRu()),
                LangUtil.pick(lang, u.getShortKk(), u.getShortRu()), u.getWebsite(),
                List.copyOf(directions), u.isDataIsSample(), u.getGisUrl(),
                LangUtil.pick(lang, u.getStudyYearsKk(), u.getStudyYearsRu()),
                u.getTuitionMin(), u.getTuitionMax(), u.getTuitionYear(), u.getTuitionSource(),
                LangUtil.pick(lang, u.getTuitionNoteKk(), u.getTuitionNoteRu()),
                u.getInstitutionType(), u.getHasDormitory(), u.getDormitorySource(),
                u.getHasMilitaryDepartment(), u.getMilitarySource());
    }

    /** Engine view of a profession: only id, study level and domain weights. Unknown domain codes are ignored. */
    public static ProfessionProfile profile(Profession p) {
        Map<CareerDomain, Double> weights = new EnumMap<>(CareerDomain.class);
        for (Map.Entry<String, BigDecimal> e : p.getDomains().entrySet()) {
            CareerDomain d = domain(e.getKey());
            if (d != null) {
                weights.put(d, e.getValue().doubleValue());
            }
        }
        return new ProfessionProfile(p.getId(), p.getEntryEducationRank(), weights);
    }

    /** Null for an unknown code instead of an exception. */
    public static CareerDomain domain(String code) {
        try {
            return CareerDomain.valueOf(code);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
