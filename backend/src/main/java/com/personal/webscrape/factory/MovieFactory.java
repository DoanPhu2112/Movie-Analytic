package com.personal.webscrape.factory;

import com.personal.webscrape.model.Movie;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class MovieFactory {
    public Movie create(String title, String externalId, String sourceUrl, String posterUrl, String director, String country, String duration) {
        Movie movie = new Movie();
        movie.setId(UUID.randomUUID());
        movie.setTitle(title);
        movie.setSlug(slugify(title));
        movie.setExternalId(externalId);
        movie.setSourceUrl(sourceUrl);
        movie.setPosterUrl(posterUrl);
        movie.setDirector(director);
        movie.setCountry(country);
        movie.setDurationMinutes(parseDurationMinutes(duration));
        movie.setCreatedAt(Instant.now());
        movie.setUpdatedAt(Instant.now());
        return movie;
    }

    public static String slugify(String input) {
        return input
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }

    private Integer parseDurationMinutes(String duration) {
        if (duration == null || duration.isBlank()) {
            return null;
        }

        String normalized = duration.replaceAll("[^0-9]", "");
        if (normalized.isBlank()) {
            return null;
        }

        return Integer.valueOf(normalized);
    }
}
