package com.qadam.dto;

import com.qadam.dto.AssessmentDtos.ResultDto;
import com.qadam.dto.AssessmentDtos.ResultSummary;
import com.qadam.dto.CatalogDtos.ProfessionCard;
import com.qadam.dto.CatalogDtos.UniversityCard;
import com.qadam.entity.FavoriteType;
import com.qadam.entity.Role;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Favorites, dashboard and admin shapes. */
public final class OtherDtos {

    private OtherDtos() {
    }

    // ---- favorites
    public record FavoriteRequest(@NotNull FavoriteType type, @NotNull Long refId) {
    }

    public record FavoritesResponse(List<ProfessionCard> professions, List<UniversityCard> universities) {
    }

    public record FavoriteIds(List<Long> professionIds, List<Long> universityIds) {
    }

    // ---- dashboard
    public record ActivityItem(String type, LocalDateTime date, String label) {
    }

    public record DashboardDto(String firstName, int profileCompletion, int testsTaken,
                               long favoriteProfessions, long favoriteUniversities,
                               ResultDto latestResult, List<ResultSummary> history, List<ActivityItem> activity) {
    }

    // ---- admin
    public record TopProfession(String name, long count) {
    }

    public record AdminStats(long users, long professions, long universities, long tests, long favorites,
                             List<TopProfession> topProfessions) {
    }

    public record AdminUser(Long id, String firstName, String lastName, String email, Role role,
                            boolean enabled, LocalDateTime createdAt) {
    }

    public record EnabledRequest(@NotNull Boolean enabled) {
    }

    /** Create/update a profession: all texts in both languages, domains = code -> weight 0.10..1.00. */
    public record ProfessionRequest(
            @NotBlank @Size(max = 80) @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*") String slug,
            @NotBlank @Size(max = 40) String categoryCode,
            @NotBlank @Size(max = 150) String nameKk, @NotBlank @Size(max = 150) String nameRu,
            @NotBlank @Size(max = 300) String shortKk, @NotBlank @Size(max = 300) String shortRu,
            @NotBlank @Size(max = 8000) String descriptionKk, @NotBlank @Size(max = 8000) String descriptionRu,
            @NotBlank @Size(max = 500) String skillsKk, @NotBlank @Size(max = 500) String skillsRu,
            @NotBlank @Size(max = 500) String challengesKk, @NotBlank @Size(max = 500) String challengesRu,
            @NotBlank @Size(max = 500) String learningKk, @NotBlank @Size(max = 500) String learningRu,
            @Min(0) @Max(100000000) Integer salaryMin, @Min(0) @Max(100000000) Integer salaryMax,
            @NotBlank String demandLevel,
            @Min(0) @Max(3) int educationRank,
            boolean popular, boolean active,
            @NotEmpty Map<String, @DecimalMin("0.10") @DecimalMax("1.00") Double> domains) {
    }

    /** Same as ProfessionRequest plus the id; returned to the admin form for editing. */
    public record ProfessionAdminDto(Long id, ProfessionRequest data) {
    }
}
