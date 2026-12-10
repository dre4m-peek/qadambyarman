package com.qadam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/** Teacher cabinet. No DTO here ever contains a student's name, e-mail or id: the summary is anonymous. */
public final class ClassroomDtos {

    private ClassroomDtos() {
    }

    public record CreateClassRequest(@NotBlank @Size(max = 80) String name) {
    }

    public record JoinClassRequest(@NotBlank @Size(max = 12) String code) {
    }

    public record ClassroomDto(Long id, String name, String joinCode, int students, LocalDateTime createdAt) {
    }

    /** What a student sees about the classes they joined. */
    public record JoinedClassDto(Long id, String name, String teacherName) {
    }

    public record DomainAverage(String code, String name, double percent) {
    }

    public record TopProfession(Long id, String slug, String name, int students) {
    }

    /** visible = false: fewer than minGroup students finished the test, so no results are shown. */
    public record ClassSummaryDto(ClassroomDto classroom, int completed, int minGroup, boolean visible,
                                  List<DomainAverage> domains, List<TopProfession> professions) {
    }
}
