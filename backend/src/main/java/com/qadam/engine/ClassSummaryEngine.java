package com.qadam.engine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Anonymous summary of a school class for the teacher. Pure Java (no Spring), so it is easy to test.
 *
 * Privacy rule: while fewer than MIN_GROUP students have finished the test, nothing about the results is
 * shown at all ("visible = false"). With 1-2 students an "average" would reveal one child's answers.
 * The summary never contains names or ids of students.
 */
public final class ClassSummaryEngine {

    public static final int MIN_GROUP = 3;

    private ClassSummaryEngine() {
    }

    /** One student's latest result: percent per career domain and the ids of the top recommended professions. */
    public record MemberResult(Map<CareerDomain, Double> percents, List<Long> topProfessionIds) {
    }

    public record ProfessionCount(long professionId, int students) {
    }

    /** averageByDomain and topProfessions are empty when visible = false. */
    public record Summary(int members, int completed, boolean visible,
                          Map<CareerDomain, Double> averageByDomain, List<ProfessionCount> topProfessions) {
    }

    /**
     * @param members   how many students joined the class
     * @param completed latest result of every student who finished the test (students without results are skipped)
     * @param topN      how many popular professions to return
     */
    public static Summary summarize(int members, List<MemberResult> completed, int topN) {
        int done = completed.size();
        if (done < MIN_GROUP) {
            return new Summary(members, done, false, new EnumMap<>(CareerDomain.class), List.of());
        }
        Map<CareerDomain, Double> sums = new EnumMap<>(CareerDomain.class);
        Map<Long, Integer> counts = new HashMap<>();
        for (MemberResult r : completed) {
            for (CareerDomain d : CareerDomain.values()) {
                sums.merge(d, r.percents().getOrDefault(d, 0.0), Double::sum);
            }
            // a profession counts once per student
            for (Long id : r.topProfessionIds().stream().distinct().toList()) {
                counts.merge(id, 1, Integer::sum);
            }
        }
        Map<CareerDomain, Double> avg = new EnumMap<>(CareerDomain.class);
        sums.forEach((d, sum) -> avg.put(d, Math.round(sum / done * 10.0) / 10.0));
        List<ProfessionCount> top = new ArrayList<>();
        counts.forEach((id, c) -> top.add(new ProfessionCount(id, c)));
        top.sort(Comparator.comparingInt(ProfessionCount::students).reversed()
                .thenComparingLong(ProfessionCount::professionId));
        return new Summary(members, done, true, avg, top.stream().limit(Math.max(0, topN)).toList());
    }
}
