package com.qadam.dto;

import com.qadam.dto.AssessmentDtos.DomainScoreDto;
import com.qadam.dto.AssessmentDtos.RecommendationDto;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/** "Match professions to my ЕНТ subjects" (public, nothing is saved). */
public final class SubjectDtos {

    private SubjectDtos() {
    }

    public record SubjectDto(String code, String name) {
    }

    public record SubjectMatchRequest(@NotEmpty @Size(max = 3) List<String> subjects) {
    }

    /** estimate is always true: the subject -> domain mapping is our own rough estimate. */
    public record SubjectMatchResult(List<DomainScoreDto> scores, List<RecommendationDto> recommendations,
                                     boolean estimate) {
    }
}
