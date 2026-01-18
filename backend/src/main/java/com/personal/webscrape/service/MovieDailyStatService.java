package com.personal.webscrape.service;

import com.personal.webscrape.model.Movie;
import com.personal.webscrape.repository.MovieDailyStatRepository;
import com.personal.webscrape.repository.MovieRepositoryImpl;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@AllArgsConstructor
public class MovieDailyStatService {
    private final MovieDailyStatRepository movieDailyStatRepository;
    private final MovieRepositoryImpl movieRepository;

    private ArrayList<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

}
