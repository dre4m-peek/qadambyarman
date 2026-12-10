package com.qadam.engine;

import com.qadam.engine.Model.DomainScore;
import com.qadam.engine.Model.EducationLevel;
import com.qadam.engine.Model.ProfessionProfile;
import com.qadam.engine.Model.Recommendation;
import com.qadam.engine.Model.Strength;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Step 2 of the algorithm: ranks professions for one user. No randomness, no AI: only arithmetic.
 *
 * With u(d) = percent(d) / 100 and w(d) = how important domain d is for the profession (0.1 .. 1.0):
 *
 *   domainFit    = sum( w(d) * u(d) ) / sum( w(d) )              (0..1)
 *   educationFit = 1                        if the profession's study level <= the user's horizon
 *                  max(0.4, 1 - 0.3 * gap)  otherwise (gap = levels above the horizon)
 *   compatibility = 100 * ( 0.85 * domainFit + 0.15 * educationFit )
 *
 * Sorted by compatibility (highest first), ties by profession id. The "strengths" list explains the result:
 * the strongest contributions w(d) * u(d) where the user scored at least 40 percent.
 */
public final class RecommendationEngine {

    public static final double DOMAIN_WEIGHT = 0.85;
    public static final double EDUCATION_WEIGHT = 0.15;
    public static final double STRENGTH_MIN_PERCENT = 40.0;
    public static final int MAX_STRENGTHS = 3;

    private RecommendationEngine() {
    }

    public static List<Recommendation> recommend(Map<CareerDomain, DomainScore> scores,
                                                 List<ProfessionProfile> professions,
                                                 EducationLevel education,
                                                 int maxResults) {
        List<Recommendation> unsorted = new ArrayList<>();
        for (ProfessionProfile p : professions) {
            double domainFit = domainFit(scores, p);
            double eduFit = educationFit(p.entryEducationRank(), education);
            double compatibility = ScoringEngine.round2(100.0 * (DOMAIN_WEIGHT * domainFit + EDUCATION_WEIGHT * eduFit));
            unsorted.add(new Recommendation(p.id(), 0, compatibility,
                    ScoringEngine.round2(100.0 * domainFit), ScoringEngine.round2(100.0 * eduFit),
                    strengths(scores, p)));
        }
        unsorted.sort(Comparator.comparingDouble(Recommendation::compatibility).reversed()
                .thenComparingLong(Recommendation::professionId));

        List<Recommendation> ranked = new ArrayList<>();
        for (int i = 0; i < Math.min(maxResults, unsorted.size()); i++) {
            Recommendation r = unsorted.get(i);
            ranked.add(new Recommendation(r.professionId(), i + 1, r.compatibility(),
                    r.domainFit(), r.educationFit(), r.strengths()));
        }
        return ranked;
    }

    /** Weighted average of the user's domain percents, as a fraction 0..1. */
    static double domainFit(Map<CareerDomain, DomainScore> scores, ProfessionProfile p) {
        double weighted = 0;
        double total = 0;
        for (Map.Entry<CareerDomain, Double> e : p.weights().entrySet()) {
            DomainScore s = scores.get(e.getKey());
            double u = s == null ? 0 : s.percent() / 100.0;
            weighted += e.getValue() * u;
            total += e.getValue();
        }
        return total == 0 ? 0.5 : weighted / total;
    }

    /** 1.0 if the user can reach the required study level, otherwise reduced (never below 0.4). */
    static double educationFit(int requiredRank, EducationLevel education) {
        int horizon = education.horizon();
        if (requiredRank <= horizon) {
            return 1.0;
        }
        return Math.max(0.4, 1.0 - 0.3 * (requiredRank - horizon));
    }

    public static List<Strength> strengths(Map<CareerDomain, DomainScore> scores, ProfessionProfile p) {
        List<Strength> all = new ArrayList<>();
        for (Map.Entry<CareerDomain, Double> e : p.weights().entrySet()) {
            DomainScore s = scores.get(e.getKey());
            if (s != null && s.percent() >= STRENGTH_MIN_PERCENT) {
                all.add(new Strength(e.getKey(), s.percent(), e.getValue()));
            }
        }
        all.sort(Comparator.comparingDouble((Strength s) -> s.professionWeight() * s.userPercent()).reversed()
                .thenComparing(s -> s.domain().ordinal()));
        return all.subList(0, Math.min(MAX_STRENGTHS, all.size()));
    }
}
