package com.personal.webscrape.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class MovieTimelineDTO {
    private UUID movieId;
    private String title;
    private String posterUrl;
    private String director;
    private String country;
    private Integer durationMinutes;
    private LocalDate from;
    private LocalDate to;
    private Long totalRevenue;
    private Integer totalTickets;
    private Integer totalShowtimes;
    private Double revenuePerShowtime;
    private Double ticketsPerShowtime;
    private List<MovieTimelinePointDTO> points;
}
