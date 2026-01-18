package com.personal.webscrape.repository;

import com.personal.webscrape.model.MovieDailyStat;

public interface MovieDailyStatRepository {
    void upsertDailyStat(MovieDailyStat stat);
}