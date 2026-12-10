package com.qadam.engine;

import com.qadam.engine.Model.Answer;
import com.qadam.engine.Model.DomainScore;
import com.qadam.engine.Model.OptionDef;
import com.qadam.engine.Model.QuestionDef;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Step 1 of the algorithm: turns the answers of one test into a percent for each of the 10 domains.
 *
 * For every domain d and every question q:
 *   SINGLE_CHOICE   : raw gets the points of the chosen option;  max = best option for d
 *   MULTIPLE_CHOICE : raw gets the sum of the chosen options;     max = sum of the best maxSelect options
 *   RATING (1..5)   : raw gets points * (rating - 1) / 4;         max = points
 * percent(d) = 100 * raw(d) / max(d), rounded to 2 decimals (0 if max is 0).
 */
public final class ScoringEngine {

    private ScoringEngine() {
    }

    /** Ids of questions that have no answer yet (in question order). */
    public static List<Long> missingQuestionIds(List<QuestionDef> questions, List<Answer> answers) {
        Set<Long> answered = new HashSet<>();
        for (Answer a : answers) {
            answered.add(a.questionId());
        }
        List<Long> missing = new ArrayList<>();
        for (QuestionDef q : questions) {
            if (!answered.contains(q.id())) {
                missing.add(q.id());
            }
        }
        return missing;
    }

    /**
     * Checks one answer against its question.
     *
     * @throws IllegalArgumentException with a short message if the answer is not allowed
     */
    public static void validate(QuestionDef q, Answer a) {
        switch (q.type()) {
            case RATING -> {
                if (a.rating() == null || a.rating() < 1 || a.rating() > 5) {
                    throw new IllegalArgumentException("Rating must be between 1 and 5 (question " + q.id() + ")");
                }
            }
            case SINGLE_CHOICE, MULTIPLE_CHOICE -> {
                int limit = q.type() == Model.QuestionType.SINGLE_CHOICE ? 1 : q.maxSelect();
                if (a.optionIds().isEmpty()) {
                    throw new IllegalArgumentException("Choose an option (question " + q.id() + ")");
                }
                if (a.optionIds().size() > limit) {
                    throw new IllegalArgumentException("Too many options (question " + q.id() + ")");
                }
                if (new HashSet<>(a.optionIds()).size() != a.optionIds().size()) {
                    throw new IllegalArgumentException("Duplicate option (question " + q.id() + ")");
                }
                Set<Long> allowed = new HashSet<>();
                for (OptionDef o : q.options()) {
                    allowed.add(o.id());
                }
                for (Long id : a.optionIds()) {
                    if (!allowed.contains(id)) {
                        throw new IllegalArgumentException("Option " + id + " does not belong to question " + q.id());
                    }
                }
            }
        }
    }

    /**
     * Scores a whole test. A question without an answer adds nothing to "raw" but still counts in "max".
     *
     * @throws IllegalArgumentException if an answer is invalid or refers to an unknown question
     */
    public static Map<CareerDomain, DomainScore> score(List<QuestionDef> questions, List<Answer> answers) {
        Map<Long, QuestionDef> byId = new HashMap<>();
        for (QuestionDef q : questions) {
            byId.put(q.id(), q);
        }
        Map<Long, Answer> answerById = new HashMap<>();
        for (Answer a : answers) {
            QuestionDef q = byId.get(a.questionId());
            if (q == null) {
                throw new IllegalArgumentException("Unknown question " + a.questionId());
            }
            validate(q, a);
            answerById.put(a.questionId(), a);
        }

        Map<CareerDomain, Double> raw = new EnumMap<>(CareerDomain.class);
        Map<CareerDomain, Double> max = new EnumMap<>(CareerDomain.class);
        for (CareerDomain d : CareerDomain.values()) {
            raw.put(d, 0.0);
            max.put(d, 0.0);
        }

        for (QuestionDef q : questions) {
            Answer a = answerById.get(q.id());
            for (CareerDomain d : CareerDomain.values()) {
                max.merge(d, questionMax(q, d), Double::sum);
                if (a != null) {
                    raw.merge(d, contribution(q, a, d), Double::sum);
                }
            }
        }

        Map<CareerDomain, DomainScore> result = new EnumMap<>(CareerDomain.class);
        for (CareerDomain d : CareerDomain.values()) {
            double m = max.get(d);
            double r = raw.get(d);
            double percent = m == 0 ? 0 : round2(100.0 * r / m);
            result.put(d, new DomainScore(d, r, m, percent));
        }
        return result;
    }

    private static double contribution(QuestionDef q, Answer a, CareerDomain d) {
        if (q.type() == Model.QuestionType.RATING) {
            int points = q.ratingPoints().getOrDefault(d, 0);
            return points * (a.rating() - 1) / 4.0;
        }
        double sum = 0;
        for (OptionDef o : q.options()) {
            if (a.optionIds().contains(o.id())) {
                sum += o.points().getOrDefault(d, 0);
            }
        }
        return sum;
    }

    private static double questionMax(QuestionDef q, CareerDomain d) {
        if (q.type() == Model.QuestionType.RATING) {
            return q.ratingPoints().getOrDefault(d, 0);
        }
        List<Integer> pts = new ArrayList<>();
        for (OptionDef o : q.options()) {
            pts.add(o.points().getOrDefault(d, 0));
        }
        pts.sort(Comparator.reverseOrder());
        int take = q.type() == Model.QuestionType.SINGLE_CHOICE ? 1 : q.maxSelect();
        double sum = 0;
        for (int i = 0; i < Math.min(take, pts.size()); i++) {
            if (pts.get(i) > 0) {
                sum += pts.get(i);
            }
        }
        return sum;
    }

    /** Rounds to 2 decimals, half up (so 12.345 gives 12.35). */
    public static double round2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
