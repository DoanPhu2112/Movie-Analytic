package com.personal.webscrape.service;

import com.personal.webscrape.dto.MovieAnalyticsSummaryDTO;
import com.personal.webscrape.dto.MovieRankingDTO;
import com.personal.webscrape.dto.MovieStatResponseDTO;

import java.time.LocalDate;
import java.util.List;

public interface MovieDailyStatService {
    List<MovieStatResponseDTO> getMovieAnalytics();

    List<MovieStatResponseDTO> getAnalyticsByRevenue();

    List<MovieStatResponseDTO> getAnalyticsByTickets();

    MovieAnalyticsSummaryDTO getSummary(LocalDate from, LocalDate to);

    List<MovieRankingDTO> getRankings(String metric, LocalDate from, LocalDate to, int limit);

}
