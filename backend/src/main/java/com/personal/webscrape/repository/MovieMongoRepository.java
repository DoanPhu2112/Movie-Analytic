package com.personal.webscrape.repository;

import com.personal.webscrape.model.Movie;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;
import java.util.UUID;

public interface MovieMongoRepository extends MongoRepository<Movie, UUID> {
    Optional<Movie> findBySlug(String slug);
}
