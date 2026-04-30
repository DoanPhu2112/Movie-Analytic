package com.personal.webscrape.service;

import com.personal.webscrape.dto.MovieAnalyticsSummaryDTO;
import com.personal.webscrape.dto.MovieRankingDTO;
import com.personal.webscrape.dto.MovieStatResponseDTO;
import com.personal.webscrape.dto.MovieTimelineDTO;
import com.personal.webscrape.dto.MovieTimelinePointDTO;
import com.personal.webscrape.model.Movie;
import com.personal.webscrape.model.MovieStat;
import com.personal.webscrape.repository.MovieRepository;
import com.personal.webscrape.repository.MovieStatRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class MovieDailyStatServiceImpl implements MovieDailyStatService {
    private final MovieStatRepository movieStatRepository;
    private final MovieRepository movieRepository;

    @Override
    public List<MovieStatResponseDTO> getMovieAnalytics() {
        return movieStatRepository.findAll()
                .stream()
                .map(this::toMovieStatResponse)
                .toList();
    }

    @Override
    public List<MovieStatResponseDTO> getAnalyticsByRevenue() {
        return movieStatRepository.findAll()
                .stream()
                .filter(stat -> stat.getRevenue() != null)
                .sorted(Comparator.comparing(MovieStat::getRevenue).reversed())
                .map(this::toMovieStatResponse)
                .toList();
    }

    @Override
    public List<MovieStatResponseDTO> getAnalyticsByTickets() {
        return movieStatRepository.findAll()
                .stream()
                .filter(stat -> stat.getTicketCount() != null)
                .sorted(Comparator.comparing(MovieStat::getTicketCount).reversed())
                .map(this::toMovieStatResponse)
                .toList();
    }

    @Override
    public MovieAnalyticsSummaryDTO getSummary(LocalDate from, LocalDate to) {
        List<MovieRankingDTO> rankings = buildRankings(from, to);
        long totalRevenue = rankings.stream().mapToLong(MovieRankingDTO::getRevenue).sum();
        int totalTickets = rankings.stream().mapToInt(MovieRankingDTO::getTicketCount).sum();
        int totalShowtimes = rankings.stream().mapToInt(MovieRankingDTO::getShowtimeCount).sum();

        return MovieAnalyticsSummaryDTO.builder()
                .from(from)
                .to(to)
                .totalRevenue(totalRevenue)
                .totalTickets(totalTickets)
                .totalShowtimes(totalShowtimes)
                .activeMovieCount(rankings.size())
                .revenueLeader(rankings.stream().max(Comparator.comparing(MovieRankingDTO::getRevenue)).orElse(null))
                .ticketLeader(rankings.stream().max(Comparator.comparing(MovieRankingDTO::getTicketCount)).orElse(null))
                .showtimeEfficiencyLeader(rankings.stream().max(Comparator.comparing(MovieRankingDTO::getRevenuePerShowtime)).orElse(null))
                .build();
    }

    @Override
    public List<MovieRankingDTO> getRankings(String metric, LocalDate from, LocalDate to, int limit) {
        Comparator<MovieRankingDTO> comparator = rankingComparator(metric);

        List<MovieRankingDTO> rankings = buildRankings(from, to)
                .stream()
                .sorted(comparator.reversed())
                .limit(limit)
                .toList();

        for (int index = 0; index < rankings.size(); index++) {
            rankings.get(index).setRank(index + 1);
        }

        return rankings;
    }

    @Override
    public MovieTimelineDTO getMovieTimeline(UUID movieId, LocalDate from, LocalDate to) {
        Movie movie = movieRepository.findById(movieId);
        List<MovieTimelinePointDTO> points = movieStatRepository.findByMovieIdAndDateBetween(movieId, from, to)
                .stream()
                .collect(Collectors.groupingBy(MovieStat::getDate))
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> toTimelinePoint(entry.getKey(), entry.getValue()))
                .toList();

        long totalRevenue = points.stream().mapToLong(point -> nullToZero(point.getRevenue())).sum();
        int totalTickets = points.stream().mapToInt(point -> nullToZero(point.getTicketCount())).sum();
        int totalShowtimes = points.stream().mapToInt(point -> nullToZero(point.getShowtimeCount())).sum();

        return MovieTimelineDTO.builder()
                .movieId(movieId)
                .title(movie.getTitle())
                .posterUrl(movie.getPosterUrl())
                .director(movie.getDirector())
                .country(movie.getCountry())
                .durationMinutes(movie.getDurationMinutes())
                .from(from)
                .to(to)
                .totalRevenue(totalRevenue)
                .totalTickets(totalTickets)
                .totalShowtimes(totalShowtimes)
                .revenuePerShowtime(safeDivide(totalRevenue, totalShowtimes))
                .ticketsPerShowtime(safeDivide(totalTickets, totalShowtimes))
                .points(points)
                .build();
    }

    private List<MovieRankingDTO> buildRankings(LocalDate from, LocalDate to) {
        List<MovieStat> stats = movieStatRepository.findByDateBetween(from, to);
        Map<UUID, Movie> moviesById = fetchMoviesById(stats);
        long totalRevenue = stats.stream().mapToLong(stat -> nullToZero(stat.getRevenue())).sum();
        int totalTickets = stats.stream().mapToInt(stat -> nullToZero(stat.getTicketCount())).sum();

        return stats.stream()
                .collect(Collectors.groupingBy(MovieStat::getMovieId))
                .values()
                .stream()
                .map(movieStats -> toRanking(movieStats, moviesById, totalRevenue, totalTickets))
                .toList();
    }

    private MovieRankingDTO toRanking(Collection<MovieStat> stats, Map<UUID, Movie> moviesById, long totalRevenue, int totalTickets) {
        MovieStat firstStat = stats.iterator().next();
        Movie movie = moviesById.get(firstStat.getMovieId());
        long revenue = stats.stream().mapToLong(stat -> nullToZero(stat.getRevenue())).sum();
        int ticketCount = stats.stream().mapToInt(stat -> nullToZero(stat.getTicketCount())).sum();
        int showtimeCount = stats.stream().mapToInt(stat -> nullToZero(stat.getShowtimeCount())).sum();

        return MovieRankingDTO.builder()
                .movieId(firstStat.getMovieId())
                .title(movie != null ? movie.getTitle() : firstStat.getTitle())
                .sourceUrl(movie != null ? movie.getSourceUrl() : firstStat.getUrl())
                .posterUrl(movie != null ? movie.getPosterUrl() : null)
                .director(movie != null ? movie.getDirector() : null)
                .country(movie != null ? movie.getCountry() : null)
                .durationMinutes(movie != null ? movie.getDurationMinutes() : null)
                .revenue(revenue)
                .ticketCount(ticketCount)
                .showtimeCount(showtimeCount)
                .revenueShare(safeDivide(revenue, totalRevenue))
                .ticketShare(safeDivide(ticketCount, totalTickets))
                .revenuePerTicket(safeDivide(revenue, ticketCount))
                .revenuePerShowtime(safeDivide(revenue, showtimeCount))
                .ticketsPerShowtime(safeDivide(ticketCount, showtimeCount))
                .build();
    }

    private Map<UUID, Movie> fetchMoviesById(List<MovieStat> stats) {
        List<UUID> movieIds = stats.stream()
                .map(MovieStat::getMovieId)
                .distinct()
                .toList();

        return movieRepository.findByIds(movieIds)
                .stream()
                .collect(Collectors.toMap(Movie::getId, Function.identity()));
    }

    private MovieTimelinePointDTO toTimelinePoint(LocalDate date, List<MovieStat> stats) {
        long revenue = stats.stream().mapToLong(stat -> nullToZero(stat.getRevenue())).sum();
        int ticketCount = stats.stream().mapToInt(stat -> nullToZero(stat.getTicketCount())).sum();
        int showtimeCount = stats.stream().mapToInt(stat -> nullToZero(stat.getShowtimeCount())).sum();

        return MovieTimelinePointDTO.builder()
                .date(date)
                .revenue(revenue)
                .ticketCount(ticketCount)
                .showtimeCount(showtimeCount)
                .revenuePerShowtime(safeDivide(revenue, showtimeCount))
                .ticketsPerShowtime(safeDivide(ticketCount, showtimeCount))
                .build();
    }

    private Comparator<MovieRankingDTO> rankingComparator(String metric) {
        if ("tickets".equalsIgnoreCase(metric) || "ticketCount".equalsIgnoreCase(metric)) {
            return Comparator.comparing(MovieRankingDTO::getTicketCount);
        }
        if ("showtimes".equalsIgnoreCase(metric) || "showtimeCount".equalsIgnoreCase(metric)) {
            return Comparator.comparing(MovieRankingDTO::getShowtimeCount);
        }
        if ("revenuePerShowtime".equalsIgnoreCase(metric)) {
            return Comparator.comparing(MovieRankingDTO::getRevenuePerShowtime);
        }
        if ("ticketsPerShowtime".equalsIgnoreCase(metric)) {
            return Comparator.comparing(MovieRankingDTO::getTicketsPerShowtime);
        }
        if ("revenuePerTicket".equalsIgnoreCase(metric)) {
            return Comparator.comparing(MovieRankingDTO::getRevenuePerTicket);
        }
        return Comparator.comparing(MovieRankingDTO::getRevenue);
    }

    private MovieStatResponseDTO toMovieStatResponse(MovieStat movieStat) {
        Movie movie = movieRepository.findById(movieStat.getMovieId());
        return MovieStatResponseDTO.from(movieStat, movie);
    }

    private long nullToZero(Long value) {
        return value == null ? 0L : value;
    }

    private int nullToZero(Integer value) {
        return value == null ? 0 : value;
    }

    private double safeDivide(double numerator, double denominator) {
        return denominator == 0 ? 0 : numerator / denominator;
    }
}