package com.personal.webscrape.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.UUID;

@Document(collection = "movies")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Movie {
    @Id
    private UUID id;

    @Indexed(unique = true)
    private String slug;

    @Field("title")
    private String title;

    @Indexed
    @Field("external_id")
    private String externalId;

    @Field("source_url")
    private String sourceUrl;

    @Field("poster_url")
    private String posterUrl;

    @Field("director")
    private String director;

    @Field("country")
    private String country;

    @Field("duration_minutes")
    private Integer durationMinutes;

    @CreatedDate
    @Field("created_at")
    private Instant createdAt;

    @LastModifiedDate
    @Field("updated_at")
    private Instant updatedAt;

}
