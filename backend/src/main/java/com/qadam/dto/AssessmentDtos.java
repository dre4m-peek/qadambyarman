package com.qadam.dto;

import com.qadam.dto.CatalogDtos.ProfessionCard;
import com.qadam.engine.Model.QuestionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/** Shapes of the career test. Note: the points of the options are NOT part of QuestionDto. */
public final class AssessmentDtos {

    private AssessmentDtos() {
    }

    public record OptionDto(Long id, String label) {
    }

    public record QuestionDto(Long id, int number, String category, QuestionType type, int maxSelect,
                              String text, List<OptionDto> options) {
    }

    public record AnswerRequest(@NotNull Long questionId, List<Long> optionIds, Integer rating) {
    }

    public record SubmitRequest(@NotEmpty @Valid List<AnswerRequest> answers) {
    }

    public record DomainScoreDto(String code, String name, double percent) {
    }

    public record RecommendationDto(int rank, double compatibility, double domainFit, double educationFit,
                                    ProfessionCard profession, List<String> reasons,
                                    List<String> challenges, String learning) {
    }

    public record ResultDto(Long id, LocalDateTime createdAt, List<DomainScoreDto> scores,
                            List<RecommendationDto> recommendations) {
    }

    public record ResultSummary(Long id, LocalDateTime createdAt, String topProfession, double topCompatibility) {
    }
}
