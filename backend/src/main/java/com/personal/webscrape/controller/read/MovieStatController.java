package com.personal.webscrape.controller.read;

import com.personal.webscrape.dto.MovieAnalyticsSummaryDTO;
import com.personal.webscrape.dto.MovieRankingDTO;
import com.personal.webscrape.dto.MovieTimelineDTO;
import com.personal.webscrape.service.MovieDailyStatService;
import com.personal.webscrape.dto.MovieStatResponseDTO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(value = "/analytics")
@AllArgsConstructor
@Slf4j
public class MovieStatController {
    private final MovieDailyStatService movieAnalyticService;

    @GetMapping("/")
    public ResponseEntity<List<MovieStatResponseDTO>> getAllAnalytics() {
        List<MovieStatResponseDTO> models = movieAnalyticService.getMovieAnalytics();
        return ResponseEntity.ok(models);
    }


    @GetMapping("/by-revenue")
    public ResponseEntity<List<MovieStatResponseDTO>> getAnalyticsByRevenue() {
        List<MovieStatResponseDTO> analyticsByRevenue = movieAnalyticService.getAnalyticsByRevenue();
        return ResponseEntity.ok(analyticsByRevenue);
    }

    @GetMapping("/by-ticket-count")
    public ResponseEntity<List<MovieStatResponseDTO>> getAnalyticByTicketCount() {
        List<MovieStatResponseDTO> analyticsByTicketCount = movieAnalyticService.getAnalyticsByTickets();
        return ResponseEntity.ok(analyticsByTicketCount);
    }

    @GetMapping("/summary")
    public ResponseEntity<MovieAnalyticsSummaryDTO> getSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        DateRange dateRange = resolveDateRange(from, to);
        return ResponseEntity.ok(movieAnalyticService.getSummary(dateRange.from(), dateRange.to()));
    }

    @GetMapping("/rankings")
    public ResponseEntity<List<MovieRankingDTO>> getRankings(
            @RequestParam(defaultValue = "revenue") String metric,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "20") int limit
    ) {
        DateRange dateRange = resolveDateRange(from, to);
        return ResponseEntity.ok(movieAnalyticService.getRankings(metric, dateRange.from(), dateRange.to(), limit));
    }

    @GetMapping("/movies/{movieId}/timeline")
    public ResponseEntity<MovieTimelineDTO> getMovieTimeline(
            @PathVariable UUID movieId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        DateRange dateRange = resolveDateRange(from, to);
        return ResponseEntity.ok(movieAnalyticService.getMovieTimeline(movieId, dateRange.from(), dateRange.to()));
    }

    private DateRange resolveDateRange(LocalDate from, LocalDate to) {
        LocalDate resolvedTo = to != null ? to : LocalDate.now();
        LocalDate resolvedFrom = from != null ? from : resolvedTo.withDayOfMonth(1);

        if (resolvedFrom.isAfter(resolvedTo)) {
            throw new IllegalArgumentException("from must be before or equal to to");
        }

        return new DateRange(resolvedFrom, resolvedTo);
    }

    private record DateRange(LocalDate from, LocalDate to) {
    }
}
