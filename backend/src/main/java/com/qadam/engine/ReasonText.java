package com.qadam.engine;

import com.qadam.engine.Model.Strength;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Builds the "why this profession matches you" sentences from the real numbers of a recommendation.
 * Nothing is stored per profession: the same templates are filled with the user's percents.
 */
public final class ReasonText {

    private ReasonText() {
    }

    public static List<String> reasons(List<Strength> strengths, double educationFit, String lang) {
        List<String> out = new ArrayList<>();
        for (Strength s : strengths) {
            String name = s.domain().displayName(lang);
            String percent = String.format(Locale.ROOT, "%.0f", s.userPercent());
            out.add(switch (lang) {
                case "ru" -> "Ваш результат в области «" + name + "» — " + percent
                        + "%, и эта область важна для профессии.";
                case "en" -> "Your score in " + name + " is " + percent
                        + "%, and this area matters for the profession.";
                default -> "«" + name + "» бағытындағы нәтижең — " + percent
                        + "%, бұл бағыт мамандық үшін маңызды.";
            });
        }
        if (educationFit < 100.0) {
            out.add(switch (lang) {
                case "ru" -> "Для этой профессии нужно более долгое обучение, поэтому совместимость немного ниже.";
                case "en" -> "This profession needs longer study, so the match is slightly lower.";
                default -> "Бұл мамандыққа ұзағырақ оқу керек, сондықтан сәйкестік сәл төмен.";
            });
        }
        if (out.isEmpty()) {
            out.add(switch (lang) {
                case "ru" -> "Совпадение основано на сумме ваших баллов по всем областям.";
                case "en" -> "The match is based on your combined scores across all areas.";
                default -> "Сәйкестік барлық бағыттағы балдарыңның қосындысына негізделген.";
            });
        }
        return out;
    }
}
