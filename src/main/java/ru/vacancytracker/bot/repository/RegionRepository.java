package ru.vacancytracker.bot.repository;

import java.util.List;

public class RegionRepository {

    private final List<String> regions = List.of(
            "Республика Адыгея (Адыгея)",
            "Республика Башкортостан",
            "Республика Бурятия",
            "Республика Алтай",
            "Республика Дагестан",
            "Республика Ингушетия",
            "Кабардино-Балкарская Республика",
            "Республика Калмыкия",
            "Карачаево-Черкесская Республика",
            "Республика Карелия",
            "Республика Коми",
            "Республика Марий Эл",
            "Республика Мордовия",
            "Республика Саха (Якутия)",
            "Республика Северная Осетия — Алания",
            "Республика Татарстан",
            "Республика Тыва",
            "Удмуртская Республика",
            "Республика Хакасия",
            "Чеченская Республика"
    );

    public List<String> getPage(int page, int size) {
        int from = page * size;
        int to = Math.min(from + size, regions.size());
        if (from >= regions.size()) return List.of();
        return regions.subList(from, to);
    }

    public int total() {
        return regions.size();
    }
}

