package com.personal.webscrape.factory;

import com.personal.webscrape.model.Movie;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class MovieFactory {
    public Movie create(String title) {
        Movie movie = new Movie();
        movie.setId(UUID.randomUUID());
        movie.setTitle(title);
        movie.setSlug(slugify(title));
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
}
