package com.personal.webscrape.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class MovieTimelinePointDTO {
    private LocalDate date;
    private Long revenue;
    private Integer ticketCount;
    private Integer showtimeCount;
    private Double revenuePerShowtime;
    private Double ticketsPerShowtime;
}
