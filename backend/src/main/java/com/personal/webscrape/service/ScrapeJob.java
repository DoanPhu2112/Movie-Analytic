package com.personal.webscrape.service;

import com.personal.webscrape.factory.MovieFactory;
import com.personal.webscrape.model.Movie;
import com.personal.webscrape.model.MovieDailyStat;
import com.personal.webscrape.repository.MovieDailyStatRepository;
import com.personal.webscrape.repository.MovieRepositoryImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ScrapeJob {
    String blogUrl = "https://boxofficevietnam.com/";

    private final MovieFactory movieFactory;
    private final MovieRepositoryImpl movieRepository;
    private final MovieDailyStatRepository movieDailyStatRepository;

    private Connection fetch() {
        Connection connection = Jsoup.connect(blogUrl);
        return connection;
    }

    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Ho_Chi_Minh")
    public void scrapeDaily() {
        log.info("Start daily scraping job");

        try {
            // 1. Fetch HTML
            Connection doc = fetch();
            // 2. Parse data
            Document document = doc.get();

            Elements rows = Objects.requireNonNull(document.getElementById("table_1")).select("tbody").first().children();
            for (int i = 0; i < rows.size(); i++) {
                Element row = rows.get(i);
                try {
                    Element firstCell = row.selectFirst("tr > td");
                    if (firstCell == null) {
                        log.info("Skipping scrape job for: {}", row.text());
                        continue;
                    }
                    String title = firstCell.text();
                    String url = firstCell.absUrl("href");

                    String revenueText = row.select("tr > td").get(1).text();
                    String ticketsText = row.select("tr > td").get(2).text();
                    String showsText = row.select("tr > td").get(3).text();

                    Movie movie = findOrCreateMovie(title, url);

                    MovieDailyStat stat = new MovieDailyStat();
                    stat.setMovieId(movie.getId());
                    stat.setDate(LocalDate.now());
                    stat.setRevenue(parseLongSafe(revenueText));
                    stat.setTicketCount((int) parseLongSafe(ticketsText));
                    stat.setShowtimeCount((int) parseLongSafe(showsText));

                    movieDailyStatRepository.upsertDailyStat(stat);
                } catch (Exception rowEx) {
                    log.warn("Failed to process row: {}", row.text(), rowEx);
                }
            }
        } catch (Exception e) {
            log.error("Scraping failed", e);
        }

        log.info("Finish daily scraping job");
    }

    private Movie findOrCreateMovie(String title, String url) {
        String slug = MovieFactory.slugify(title);
        Optional<Movie> existing = movieRepository.findBySlug(slug);
        if (existing.isPresent()) {
            return existing.get();
        }
        Movie movie = movieFactory.create(title);
        return movieRepository.save(movie);
    }

    private long parseLongSafe(String value) {
        try {
            String normalized = value.replaceAll("[^0-9]", "");
            if (normalized.isEmpty()) {
                return 0L;
            }
            return Long.parseLong(normalized);
        } catch (NumberFormatException ex) {
            log.warn("Unable to parse number from '{}', defaulting to 0", value);
            return 0L;
        }
    }
}
