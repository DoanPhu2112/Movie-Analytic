package com.personal.webscrape.repository;

import com.personal.webscrape.model.MovieStat;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface MovieStatRepository extends MongoRepository<MovieStat, ObjectId> {
    List<MovieStat> findByDateBetween(LocalDate from, LocalDate to);

    List<MovieStat> findByDate(LocalDate date);

    List<MovieStat> findByMovieIdAndDateBetween(UUID movieId, LocalDate from, LocalDate to);
}