package com.personal.webscrape.repository;

import com.personal.webscrape.model.Movie;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class MovieRepositoryImpl implements MovieRepository {
    private final MovieMongoRepository movieMongoRepository;

    @Override
    public Optional<Movie> findBySlug(String slug) {
        return movieMongoRepository.findBySlug(slug);
    }

    @Override
    public Movie save(Movie movie) {
        // ensure id is set if missing
        if (movie.getId() == null) {
            movie.setId(UUID.randomUUID());
        }
        return movieMongoRepository.save(movie);
    }

    @Override
    public List<Movie> findAll() {
        return movieMongoRepository.findAll();
    }

    @Override
    public Movie findById(UUID id) {
        return movieMongoRepository.findById(id).orElseThrow(() -> new RuntimeException("Movie not found with id: " + id));
    }

    @Override
    public List<Movie> findByIds(List<UUID> ids) {
        return movieMongoRepository.findAllById(ids);
    }
}
