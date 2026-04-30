package com.personal.webscrape.service;

import com.personal.webscrape.dto.BoxOfficeResponse;
import com.personal.webscrape.factory.MovieFactory;
import com.personal.webscrape.model.Movie;
import com.personal.webscrape.model.MovieStat;
import com.personal.webscrape.repository.MovieStatRepository;
import com.personal.webscrape.repository.MovieRepositoryImpl;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;

import com.personal.webscrape.config.ScrapeProperties;

import java.util.List;
import java.util.Optional;

import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import java.util.Arrays;
import java.util.Collections;

@Service
@Slf4j
@RequiredArgsConstructor
public class ScrapeJob {
    String blogUrl = "https://boxofficevietnam.com/api/boxoffice";

    private final ScrapeProperties scrapeProperties;

    private final MovieFactory movieFactory;
    private final MovieRepositoryImpl movieRepository;
    private final MovieStatRepository movieDailyStatRepository;

    private List<BoxOfficeResponse> fetch() {
        // Use RestTemplate and typed array response to avoid LinkedHashMap deserialization
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        if (scrapeProperties.getHeaders() != null && !scrapeProperties.getHeaders().isEmpty()) {
            scrapeProperties.getHeaders().forEach(headers::add);
        }
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<BoxOfficeResponse[]> response = restTemplate.exchange(blogUrl, HttpMethod.GET, entity, BoxOfficeResponse[].class);
        BoxOfficeResponse[] body = response.getBody();
        if (body == null) {
            return Collections.emptyList();
        }
        return Arrays.asList(body);
    }

    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Ho_Chi_Minh")
    public void scrapeDaily() {
        scrapeHandler();
    }

    public void scrapeHandler() {
        List<BoxOfficeResponse> responseDTO = fetch();
        if (responseDTO == null) {
            log.warn("Received null or empty response from API");
            return;
        }

        responseDTO.forEach(analytic -> {
            try {
                String title = analytic.getName();
                Name name = new Name(title);
                Movie movie = findOrCreateMovie(analytic, name);

                movieDailyStatRepository.save(MovieStat.builder()
                        .url(name.url)
                        .movieId(movie.getId())
                        .title(movie.getTitle())
                        .date(LocalDate.now())
                        .revenue(parseLongSafe(analytic.getTotalEarning()))
                        .ticketCount(Integer.valueOf(analytic.getTotalTickets()))
                        .showtimeCount(Integer.valueOf(analytic.getTotalScreen()))
                        .scrapedAt(Instant.now())
                        .build());

            } catch (Exception ex) {
                log.error("Error processing movie '{}': {}", analytic.getName(), ex.getMessage(), ex);
            }
        });
    }

    private Movie findOrCreateMovie(BoxOfficeResponse analytic, Name name) {
        String slug = MovieFactory.slugify(name.title);
        Optional<Movie> existing = movieRepository.findBySlug(slug);
        if (existing.isPresent()) {
            return existing.get();
        }
        Movie movie = movieFactory.create(
                name.title,
                analytic.getId(),
                name.url,
                analytic.getPosterUrl(),
                analytic.getDirector(),
                analytic.getCountry(),
                analytic.getDuration());
        return movieRepository.save(movie);
    }

    private long parseLongSafe(String value) {
        try {
            String normalized = value.replaceAll("[^0-9]", "");
            if (normalized.isEmpty()) {
                return 0L;
            }
            return Long.parseLong(normalized);
        } catch (NumberFormatException ex) {
            log.warn("Unable to parse number from '{}', defaulting to 0", value);
            return 0L;
        }
    }
}

class Name {
    String url;
    String title;

    public Name(String name) {
        if (name.contains("||")) {
            String[] parts = name .split("\\|\\|");
            if (parts.length == 2) {
                this.url = parts[0].trim();
                this.title = parts[1].trim();
            } else {
                throw new IllegalArgumentException("Invalid name format: " + name);
            }
        } else {
            this.title = name.trim();
        }

    }
}