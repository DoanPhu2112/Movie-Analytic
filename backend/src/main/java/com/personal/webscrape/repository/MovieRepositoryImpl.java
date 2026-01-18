package com.personal.webscrape.repository;

import com.personal.webscrape.model.Movie;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MovieRepositoryImpl {
    private final MongoTemplate mongoTemplate;

    public Optional<Movie> findBySlug(String slug) {
        Query query = Query.query(Criteria.where("slug").is(slug));
        return Optional.ofNullable(mongoTemplate.findOne(query, Movie.class));
    }

    public Movie save(Movie movie) {
        return mongoTemplate.save(movie);
    }

    public List<Movie> findAll() {
        return mongoTemplate.findAll(Movie.class);
    }
}
