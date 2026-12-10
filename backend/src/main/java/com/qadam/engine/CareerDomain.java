package com.qadam.engine;

/**
 * The 10 career categories from the project specification.
 * Every answer in the test gives points to one or more of these domains.
 * Pure Java (no Spring), so it can be tested anywhere.
 */
public enum CareerDomain {
    TECHNOLOGY("Технология", "Технология", "Technology"),
    ENGINEERING("Инженерия", "Инженерия", "Engineering"),
    SCIENCE("Ғылым", "Наука", "Science"),
    MEDICINE("Медицина", "Медицина", "Medicine"),
    BUSINESS("Бизнес", "Бизнес", "Business"),
    FINANCE("Қаржы", "Финансы", "Finance"),
    ART_DESIGN("Өнер және дизайн", "Искусство и дизайн", "Art and Design"),
    EDUCATION("Білім беру", "Образование", "Education"),
    COMMUNICATION("Коммуникация", "Коммуникации", "Communication"),
    SOCIAL_SCIENCES("Әлеуметтік ғылымдар", "Социальные науки", "Social Sciences");

    private final String kk;
    private final String ru;
    private final String en;

    CareerDomain(String kk, String ru, String en) {
        this.kk = kk;
        this.ru = ru;
        this.en = en;
    }

    /** Display name in "kk", "ru" or "en" (anything else gives Kazakh). */
    public String displayName(String lang) {
        if ("ru".equals(lang)) {
            return ru;
        }
        if ("en".equals(lang)) {
            return en;
        }
        return kk;
    }
}
