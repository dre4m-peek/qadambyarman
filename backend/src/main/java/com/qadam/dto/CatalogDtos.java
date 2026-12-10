package com.qadam.dto;

import java.util.List;

/** Shapes of the public catalog: professions and universities (already in the requested language). */
public final class CatalogDtos {

    private CatalogDtos() {
    }

    public record PageDto<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
    }

    public record CategoryDto(String code, String name) {
    }

    public record ProfessionCard(Long id, String slug, String name, String shortDescription,
                                 String categoryCode, String categoryName, List<String> skills,
                                 Integer salaryMin, Integer salaryMax, String demandLevel,
                                 boolean popular, boolean dataIsSample, int educationRank) {
    }

    public record DomainWeightDto(String code, String name, double weight) {
    }

    /** entSubjects: school subjects that help most for this profession (our own estimate, see EntSubject). */
    public record ProfessionDetail(ProfessionCard card, String description, List<String> challenges,
                                   String learning, int educationRank, List<DomainWeightDto> domains,
                                   List<UniversityCard> universities, List<SubjectDtos.SubjectDto> entSubjects,
                                   List<SimilarDto> similar) {
    }

    /** A profession similar to another one: similarity 0..100 and the names of the career areas they share. */
    public record SimilarDto(ProfessionCard card, double similarity, List<String> sharedDomains) {
    }

    /**
     * gisUrl, studyYears, tuition*: all may be null = "no data". Tuition is in tenge per year and comes
     * from news articles (tuitionSource), so it is approximate.
     * institutionType is UNIVERSITY or COLLEGE; hasDormitory / hasMilitaryDepartment: null = "no data",
     * the *Source fields say where the fact was taken from.
     */
    public record UniversityCard(Long id, String slug, String name, String cityCode, String city,
                                 String shortDescription, String website, List<String> directions,
                                 boolean dataIsSample, String gisUrl, String studyYears,
                                 Integer tuitionMin, Integer tuitionMax, Integer tuitionYear,
                                 String tuitionSource, String tuitionNote,
                                 String institutionType, Boolean hasDormitory, String dormitorySource,
                                 Boolean hasMilitaryDepartment, String militarySource) {
    }

    public record ProgramDto(String name, String categoryCode, String categoryName) {
    }

    public record UniversityDetail(UniversityCard card, String admission, List<ProgramDto> programs) {
    }
}
