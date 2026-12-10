package com.qadam.engine;

import com.qadam.engine.Model.DomainScore;
import com.qadam.engine.Model.EducationLevel;
import com.qadam.engine.Model.ProfessionProfile;
import com.qadam.engine.Model.Recommendation;
import com.qadam.engine.Model.Strength;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * "Choose your ЕНТ subjects, see matching professions". No randomness, no AI:
 *
 *   1. Every chosen subject gives 0..5 affinity points to each of the 10 domains (see EntSubject).
 *   2. For a domain:  percent = sum of the points of the chosen subjects / (5 * number of subjects) * 100
 *   3. These percents are put into the SAME recommendation formula as the career test
 *      (RecommendationEngine), with the education level of a school student.
 *
 * The result is a rough hint, not a prediction: the mapping subject -> domain is our own estimate.
 */
public final class SubjectMatcher {

    public static final int MIN_SUBJECTS = 1;
    public static final int MAX_SUBJECTS = 3;

    private SubjectMatcher() {
    }

    /** Domain percents of a subject choice. Throws IllegalArgumentException for 0, too many or repeated subjects. */
    public static Map<CareerDomain, DomainScore> scores(List<EntSubject> subjects) {
        if (subjects == null || subjects.size() < MIN_SUBJECTS || subjects.size() > MAX_SUBJECTS) {
            throw new IllegalArgumentException(
                    "Choose from " + MIN_SUBJECTS + " to " + MAX_SUBJECTS + " subjects");
        }
        Set<EntSubject> seen = new HashSet<>();
        for (EntSubject s : subjects) {
            if (s == null || !seen.add(s)) {
                throw new IllegalArgumentException("Subjects must be known and not repeated");
            }
        }
        double max = (double) EntSubject.MAX_POINTS * subjects.size();
        Map<CareerDomain, DomainScore> result = new EnumMap<>(CareerDomain.class);
        for (CareerDomain d : CareerDomain.values()) {
            double raw = 0;
            for (EntSubject s : subjects) {
                raw += s.pointsFor(d);
            }
            result.put(d, new DomainScore(d, raw, max, ScoringEngine.round2(raw / max * 100.0)));
        }
        return result;
    }

    /** Ranks the professions for a subject choice (the user is treated as a school student). */
    public static List<Recommendation> recommend(List<EntSubject> subjects,
                                                 List<ProfessionProfile> professions, int maxResults) {
        return RecommendationEngine.recommend(scores(subjects), professions, EducationLevel.SCHOOL, maxResults);
    }

    /**
     * The school subjects that help most for one profession ("what to take at school" in the roadmap):
     * score of a subject = sum over domains of (profession weight x subject points). Highest first, ties by the
     * order of the subjects in EntSubject; subjects with score 0 are never returned.
     */
    public static List<EntSubject> subjectsFor(ProfessionProfile profile, int max) {
        record Scored(EntSubject subject, double score) {
        }
        List<Scored> all = new ArrayList<>();
        for (EntSubject s : EntSubject.values()) {
            double score = 0;
            for (Map.Entry<CareerDomain, Double> w : profile.weights().entrySet()) {
                score += w.getValue() * s.pointsFor(w.getKey());
            }
            if (score > 0) {
                all.add(new Scored(s, score));
            }
        }
        all.sort((a, b) -> Double.compare(b.score(), a.score()));   // stable: ties keep the enum order
        List<EntSubject> out = new ArrayList<>();
        for (int i = 0; i < Math.min(max, all.size()); i++) {
            out.add(all.get(i).subject());
        }
        return out;
    }

    /** Short "why" sentences built from the real numbers (same idea as ReasonText, but about subjects). */
    public static List<String> reasons(List<Strength> strengths, String lang) {
        List<String> out = new ArrayList<>();
        for (Strength s : strengths) {
            String name = s.domain().displayName(lang);
            String percent = String.format(Locale.ROOT, "%.0f", s.userPercent());
            out.add(switch (lang) {
                case "ru" -> "Выбранные предметы совпадают с областью «" + name + "» на " + percent
                        + "%, и эта область важна для профессии.";
                default -> "Таңдалған пәндер «" + name + "» бағытымен " + percent
                        + "% сәйкес келеді, бұл бағыт мамандық үшін маңызды.";
            });
        }
        if (out.isEmpty()) {
            out.add("ru".equals(lang)
                    ? "Совпадение основано на сумме баллов выбранных предметов по всем областям."
                    : "Сәйкестік таңдалған пәндердің барлық бағыттағы балдарының қосындысына негізделген.");
        }
        return out;
    }
}
