package com.personal.webscrape.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class MovieAnalyticsSummaryDTO {
    private LocalDate from;
    private LocalDate to;
    private Long totalRevenue;
    private Integer totalTickets;
    private Integer totalShowtimes;
    private Integer activeMovieCount;
    private MovieRankingDTO revenueLeader;
    private MovieRankingDTO ticketLeader;
    private MovieRankingDTO showtimeEfficiencyLeader;
}
