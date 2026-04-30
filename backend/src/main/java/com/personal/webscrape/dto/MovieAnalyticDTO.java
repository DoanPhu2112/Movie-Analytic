package com.personal.webscrape.dto;

import lombok.Builder;

@Builder
public class MovieAnalyticDTO {
    private String id;
    private String title;
    private Long totalEarning;
    private String totalTickets;
    private String totalScreen;
    private String posterUrl;
    private String director;
    private String duration;
    private String country;
}
