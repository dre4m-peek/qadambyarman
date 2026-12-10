package com.qadam.engine;

import static com.qadam.engine.CareerDomain.*;

import java.util.EnumMap;
import java.util.Map;

/**
 * School subjects a student can choose for the ЕНТ (unified national test) as profile subjects, plus the
 * creative exam. Every subject has "affinity" points (0..5) to the 10 career domains.
 *
 * IMPORTANT: these points are OUR OWN ESTIMATE (a school subject hints at an interest area). They are not an
 * official list of ЕНТ combinations and not a statistical model: the site says so to the user.
 */
public enum EntSubject {
    MATH("Математика", "Математика", "Mathematics",
            TECHNOLOGY, 4, ENGINEERING, 4, SCIENCE, 4, FINANCE, 4, BUSINESS, 2),
    PHYSICS("Физика", "Физика", "Physics",
            ENGINEERING, 5, SCIENCE, 4, TECHNOLOGY, 3),
    CHEMISTRY("Химия", "Химия", "Chemistry",
            SCIENCE, 5, MEDICINE, 4, ENGINEERING, 2),
    BIOLOGY("Биология", "Биология", "Biology",
            MEDICINE, 5, SCIENCE, 4),
    GEOGRAPHY("География", "География", "Geography",
            SCIENCE, 3, SOCIAL_SCIENCES, 3, EDUCATION, 1),
    WORLD_HISTORY("Дүниежүзі тарихы", "Всемирная история", "World history",
            SOCIAL_SCIENCES, 5, EDUCATION, 3, COMMUNICATION, 2),
    INFORMATICS("Информатика", "Информатика", "Computer science",
            TECHNOLOGY, 5, ENGINEERING, 2, BUSINESS, 1),
    FOREIGN_LANGUAGE("Шет тілі", "Иностранный язык", "Foreign language",
            COMMUNICATION, 4, EDUCATION, 3, BUSINESS, 3, SOCIAL_SCIENCES, 2),
    LANGUAGE_LITERATURE("Тіл және әдебиет", "Язык и литература", "Language and literature",
            COMMUNICATION, 5, EDUCATION, 4, ART_DESIGN, 3, SOCIAL_SCIENCES, 3),
    LAW("Құқық негіздері", "Основы права", "Fundamentals of law",
            SOCIAL_SCIENCES, 5, BUSINESS, 3, FINANCE, 1),
    CREATIVE("Шығармашылық емтихан", "Творческий экзамен", "Creative exam",
            ART_DESIGN, 5, COMMUNICATION, 3, EDUCATION, 1);

    /** The biggest affinity a subject can give to one domain. */
    public static final int MAX_POINTS = 5;

    private final String kk;
    private final String ru;
    private final String en;
    private final Map<CareerDomain, Integer> points = new EnumMap<>(CareerDomain.class);

    EntSubject(String kk, String ru, String en, Object... domainAndPoints) {
        this.kk = kk;
        this.ru = ru;
        this.en = en;
        for (int i = 0; i < domainAndPoints.length; i += 2) {
            points.put((CareerDomain) domainAndPoints[i], (Integer) domainAndPoints[i + 1]);
        }
    }

    public String displayName(String lang) {
        if ("ru".equals(lang)) {
            return ru;
        }
        return "en".equals(lang) ? en : kk;
    }

    /** Points 0..5 of this subject for a domain (0 if the subject says nothing about it). */
    public int pointsFor(CareerDomain domain) {
        return points.getOrDefault(domain, 0);
    }

    /** Null for an unknown code instead of an exception. */
    public static EntSubject fromCode(String code) {
        try {
            return EntSubject.valueOf(code);
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }
}
