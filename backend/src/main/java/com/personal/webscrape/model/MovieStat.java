package com.personal.webscrape.model;


import lombok.Builder;
import lombok.Data;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Document(collection = "movie_stats")
@Data
@Builder
public class MovieStat {
    @Id
    private ObjectId id;

    private UUID movieId;

    private String url;

    @Field("title")
    private String title;

    @Field("date")
    private LocalDate date;

    @Field("revenue")
    private Long revenue; // VND minor unit

    @Field("ticket_count")
    private Integer ticketCount;

    @Field("showtime_count")
    private Integer showtimeCount;

    @Field("scraped_at")
    private Instant scrapedAt;
}
