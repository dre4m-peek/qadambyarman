package com.qadam.service;

/**
 * The database has texts in two languages: Kazakh ("kk", default) and Russian ("ru").
 * The English interface ("en") reuses the Russian texts of the catalog (professions, universities, questions).
 */
public final class LangUtil {

    private LangUtil() {
    }

    public static String normalize(String lang) {
        if (lang == null) {
            return "kk";
        }
        String l = lang.toLowerCase();
        return l.startsWith("ru") || l.startsWith("en") ? "ru" : "kk";
    }

    public static String pick(String lang, String kk, String ru) {
        return "ru".equals(normalize(lang)) ? ru : kk;
    }
}
