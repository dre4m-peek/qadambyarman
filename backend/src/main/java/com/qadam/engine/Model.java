package com.qadam.engine;

import java.util.List;
import java.util.Map;

/**
 * Small immutable data classes (Java records) used by the scoring and recommendation engines.
 * They contain no database or Spring code: the services build them from database rows.
 */
public final class Model {

    private Model() {
    }

    public enum QuestionType {
        SINGLE_CHOICE, MULTIPLE_CHOICE, RATING
    }

    /** Education level chosen at registration. "horizon" = how many study stages the person can still plan. */
    public enum EducationLevel {
        SCHOOL(3), COLLEGE(2), UNIVERSITY(2), GRADUATE(1), WORKING(1);

        private final int horizon;

        EducationLevel(int horizon) {
            this.horizon = horizon;
        }

        public int horizon() {
            return horizon;
        }
    }

    /** One answer option and the points (0..5) it gives to each domain. */
    public record OptionDef(long id, Map<CareerDomain, Integer> points) {
        public OptionDef {
            points = Map.copyOf(points);
        }
    }

    /**
     * One question. For RATING questions "ratingPoints" says how many points a rating of 5 gives
     * to each domain (rating 1 gives 0, rating 5 gives the full amount).
     */
    public record QuestionDef(long id, QuestionType type, int maxSelect,
                              List<OptionDef> options, Map<CareerDomain, Integer> ratingPoints) {
        public QuestionDef {
            options = List.copyOf(options);
            ratingPoints = Map.copyOf(ratingPoints);
        }
    }

    /** The user's answer to one question: chosen option ids, or a rating 1..5. */
    public record Answer(long questionId, List<Long> optionIds, Integer rating) {
        public Answer {
            optionIds = optionIds == null ? List.of() : List.copyOf(optionIds);
        }
    }

    /** Score of one domain: points collected, maximum possible and percent (0..100, two decimals). */
    public record DomainScore(CareerDomain domain, double raw, double max, double percent) {
    }

    /** What a profession needs: weight 0.1..1.0 per domain, and the study level it requires (0..3). */
    public record ProfessionProfile(long id, int entryEducationRank, Map<CareerDomain, Double> weights) {
        public ProfessionProfile {
            weights = Map.copyOf(weights);
        }
    }

    /** A domain that helped a recommendation: how strong the user is there and how important it is for the job. */
    public record Strength(CareerDomain domain, double userPercent, double professionWeight) {
    }

    /** A profession that looks like another one: similarity 0..100 and the areas both of them need most. */
    public record SimilarProfession(long professionId, double similarity, List<CareerDomain> sharedDomains) {
        public SimilarProfession {
            sharedDomains = List.copyOf(sharedDomains);
        }
    }

    /** One ranked recommendation. Compatibility is 0..100 with two decimals. */
    public record Recommendation(long professionId, int rank, double compatibility,
                                 double domainFit, double educationFit, List<Strength> strengths) {
    }
}
