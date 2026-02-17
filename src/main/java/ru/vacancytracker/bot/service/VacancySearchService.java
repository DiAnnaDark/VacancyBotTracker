package ru.vacancytracker.bot.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VacancySearchService {

    public List<String> searchVacancies(
            Integer region,
            Integer experience,
            Integer salary,
            String keyword
    ) {
        int safeRegion = region == null ? 0 : region;
        int safeExp = experience == null ? -1 : experience;
        int safeSalary = salary == null ? 0 : salary;
        String safeKeyword = keyword == null ? "" : keyword.trim();

        List<String> result = new ArrayList<>();

        String kwLabel = safeKeyword.isBlank() ? "без ключевого слова" : safeKeyword;

        for (int i = 1; i <= 15; i++) {
            result.add(formatVacancy(
                    "Компания " + i + " («" + kwLabel + "»)",
                    buildSalaryRange(safeSalary, i),
                    buildExperienceLabel(safeExp),
                    "https://example.com/" + i,
                    safeRegion
            ));
        }

        return result;
    }

    private String formatVacancy(String company, String salaryRange, String exp, String url, int region) {

        String regionLine = (region > 0) ? ("Регион: " + region + "\n") : "";

        return String.format(Locale.ROOT,
                "%s" +
                        "Компания: %s%n" +
                        "Зарплата: %s%n" +
                        "Опыт: %s%n" +
                        "Подробнее: %s",
                regionLine,
                company,
                salaryRange,
                exp,
                url
        );
    }

    private String buildSalaryRange(int minSalary, int index) {
        if (minSalary <= 0) return "не указана";

        int from = minSalary + (index * 1000);
        int to = from + 25000;

        return from + "–" + to + " руб.";
    }

    private String buildExperienceLabel(int exp) {
        return switch (exp) {
            case -1 -> "не учитывать";
            case 0 -> "без опыта";
            case 1 -> "от 1 года";
            case 3 -> "от 3 лет";
            case 5 -> "от 5 лет";
            default -> "от " + exp + " лет";
        };
    }
}



