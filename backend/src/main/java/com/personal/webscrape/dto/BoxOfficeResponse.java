package com.personal.webscrape.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class BoxOfficeResponse {
    private String id;

    private String name;

    @JsonProperty("SUM(earning)")
    private String totalEarning;

    @JsonProperty("SUM(tickets)")
    private String totalTickets;

    @JsonProperty("SUM(ss)")
    private String totalScreen;

    @JsonProperty("tmdb_poster")
    private String posterUrl;

    @JsonProperty("tmdb_director")
    private String director;

    @JsonProperty("tmdb_duration")
    private String duration;

    @JsonProperty("tmdb_country")
    private String country;
}
