package com.personal.webscrape.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class MovieRankingDTO {
    private Integer rank;
    private UUID movieId;
    private String title;
    private String sourceUrl;
    private String posterUrl;
    private String director;
    private String country;
    private Integer durationMinutes;
    private Long revenue;
    private Integer ticketCount;
    private Integer showtimeCount;
    private Double revenueShare;
    private Double ticketShare;
    private Double revenuePerTicket;
    private Double revenuePerShowtime;
    private Double ticketsPerShowtime;
}
