package com.personal.webscrape.service;

import com.personal.webscrape.dto.MovieAnalyticsSummaryDTO;
import com.personal.webscrape.dto.MovieRankingDTO;
import com.personal.webscrape.dto.MovieStatResponseDTO;
import com.personal.webscrape.dto.MovieTimelineDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface MovieDailyStatService {
    List<MovieStatResponseDTO> getMovieAnalytics();

    List<MovieStatResponseDTO> getAnalyticsByRevenue();

    List<MovieStatResponseDTO> getAnalyticsByTickets();

    MovieAnalyticsSummaryDTO getSummary(LocalDate from, LocalDate to);

    List<MovieRankingDTO> getRankings(String metric, LocalDate from, LocalDate to, int limit);

    MovieTimelineDTO getMovieTimeline(UUID movieId, LocalDate from, LocalDate to);

}
