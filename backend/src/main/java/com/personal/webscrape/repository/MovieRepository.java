package com.personal.webscrape.repository;

import com.personal.webscrape.model.Movie;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MovieRepository {
    Movie save(Movie movie);
    Optional<Movie> findBySlug(String slug);
    List<Movie> findAll();
    Movie findById(UUID id);
    List<Movie> findByIds(List<UUID> ids);
}
