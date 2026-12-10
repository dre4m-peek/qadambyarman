package com.qadam.engine;

import com.qadam.engine.Model.ProfessionProfile;
import com.qadam.engine.Model.SimilarProfession;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * "Similar professions": which professions need the same kind of person as a given one.
 * No randomness, no AI: every profession is a list of 10 weights (one per career area, 0 = not needed),
 * and two professions are compared with the cosine of the angle between their two lists:
 *
 *   similarity = 100 * sum( a(d) * b(d) ) / ( sqrt(sum a(d)^2) * sqrt(sum b(d)^2) )
 *
 * 100 = the same mix of areas, 0 = nothing in common. Results below {@link #MIN_SIMILARITY} are dropped so that
 * we never call two unrelated professions "similar". Sorted by similarity, ties by profession id.
 * "sharedDomains" = areas that both professions need, strongest common weight first (min of the two weights).
 */
public final class SimilarityEngine {

    public static final double MIN_SIMILARITY = 30.0;
    public static final int MAX_SHARED_DOMAINS = 2;

    private SimilarityEngine() {
    }

    public static List<SimilarProfession> similar(ProfessionProfile target, List<ProfessionProfile> all, int maxResults) {
        List<SimilarProfession> found = new ArrayList<>();
        for (ProfessionProfile other : all) {
            if (other.id() == target.id()) {
                continue;
            }
            double s = ScoringEngine.round2(100.0 * cosine(target.weights(), other.weights()));
            if (s >= MIN_SIMILARITY) {
                found.add(new SimilarProfession(other.id(), s, shared(target.weights(), other.weights())));
            }
        }
        found.sort(Comparator.comparingDouble(SimilarProfession::similarity).reversed()
                .thenComparingLong(SimilarProfession::professionId));
        return found.size() <= maxResults ? found : new ArrayList<>(found.subList(0, Math.max(0, maxResults)));
    }

    /** Cosine of two weight lists, 0..1 (0 if one of them is empty). */
    static double cosine(Map<CareerDomain, Double> a, Map<CareerDomain, Double> b) {
        double dot = 0;
        double na = 0;
        double nb = 0;
        for (CareerDomain d : CareerDomain.values()) {
            double x = a.getOrDefault(d, 0.0);
            double y = b.getOrDefault(d, 0.0);
            dot += x * y;
            na += x * x;
            nb += y * y;
        }
        return na == 0 || nb == 0 ? 0 : dot / (Math.sqrt(na) * Math.sqrt(nb));
    }

    private static List<CareerDomain> shared(Map<CareerDomain, Double> a, Map<CareerDomain, Double> b) {
        List<CareerDomain> both = new ArrayList<>();
        for (CareerDomain d : CareerDomain.values()) {
            if (a.containsKey(d) && b.containsKey(d)) {
                both.add(d);
            }
        }
        both.sort(Comparator.comparingDouble((CareerDomain d) -> Math.min(a.get(d), b.get(d))).reversed()
                .thenComparingInt(CareerDomain::ordinal));
        return both.size() <= MAX_SHARED_DOMAINS ? both : new ArrayList<>(both.subList(0, MAX_SHARED_DOMAINS));
    }
}
