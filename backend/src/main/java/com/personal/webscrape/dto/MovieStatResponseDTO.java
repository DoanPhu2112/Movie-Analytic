package com.personal.webscrape.dto;

import com.personal.webscrape.model.Movie;
import com.personal.webscrape.model.MovieStat;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class MovieStatResponseDTO {
    private UUID id;
    private String title;
    private LocalDate date;
    private Long revenue;
    private Integer ticketCount;
    private Integer showtimeCount;

    public static MovieStatResponseDTO from(MovieStat movieStat, Movie movie) {
        if (movieStat == null) throw new IllegalArgumentException("MovieStat model cannot be null");
        MovieStatResponseDTO dto = new MovieStatResponseDTO();
        dto.setId(movieStat.getMovieId());
        dto.setTitle(movie.getTitle());
        dto.setDate(movieStat.getDate());
        dto.setRevenue(movieStat.getRevenue());
        dto.setTicketCount(movieStat.getTicketCount());
        dto.setShowtimeCount(movieStat.getShowtimeCount());
        return dto;
    }
}
