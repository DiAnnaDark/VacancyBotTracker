package ru.vacancytracker.bot.service;

import ru.vacancytracker.bot.repository.RegionRepository;

import java.util.List;

public class RegionService {

    private static final int PAGE_SIZE = 10;
    private final RegionRepository repository;

    public RegionService(RegionRepository repository) {
        this.repository = repository;
    }

    public List<String> page(int page) {
        return repository.getPage(page, PAGE_SIZE);
    }

    public boolean hasNext(int page) {
        return (page + 1) * PAGE_SIZE < repository.total();
    }

    public boolean hasPrev(int page) {
        return page > 0;
    }
}

