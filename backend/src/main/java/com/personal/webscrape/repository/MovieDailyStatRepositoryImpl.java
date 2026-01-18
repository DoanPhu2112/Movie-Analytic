package com.personal.webscrape.repository;

import com.personal.webscrape.model.MovieDailyStat;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.time.Instant;

@Repository
@RequiredArgsConstructor
public class MovieDailyStatRepositoryImpl implements MovieDailyStatRepository {
    private final MongoTemplate mongoTemplate;

    @Override
    public void upsertDailyStat(MovieDailyStat stat) {
        Query query = Query.query(
                Criteria.where("movie_id").is(stat.getMovieId())
                        .and("date").is(stat.getDate())
        );

        Update update = new Update()
                .set("movie_id", stat.getMovieId())
                .set("date", stat.getDate())
                .set("revenue", stat.getRevenue())
                .set("ticket_count", stat.getTicketCount())
                .set("showtime_count", stat.getShowtimeCount())
                .set("scraped_at", Instant.now());

        mongoTemplate.upsert(query, update, MovieDailyStat.class);
    }
}
