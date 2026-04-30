<script setup lang="ts">
import { computed } from 'vue'
import type { MovieAnalyticsSeed } from '@/data/movieAnalyticsSeed'
import { formatNumber, formatVnd, safeDivide } from '@/utils/analyticsFormat'

const props = defineProps<{
  periodLabel: string
  movies: MovieAnalyticsSeed[]
}>()

const emptyMovie: MovieAnalyticsSeed = {
  id: 'empty',
  title: 'No data',
  shortTitle: 'No data',
  country: 'N/A',
  director: 'N/A',
  durationMinutes: 0,
  revenue: 0,
  ticketCount: 0,
  showtimeCount: 0,
  growthPercent: 0,
  posterUrl: '',
  dailyRevenue: [],
  dailyTickets: [],
  dailyShowtimes: [],
}

const totalRevenue = computed(() => props.movies.reduce((sum, movie) => sum + movie.revenue, 0))
const totalTickets = computed(() => props.movies.reduce((sum, movie) => sum + movie.ticketCount, 0))
const totalShowtimes = computed(() => props.movies.reduce((sum, movie) => sum + movie.showtimeCount, 0))
const fallbackMovie = computed(() => props.movies[0] ?? emptyMovie)
const topMovie = computed(() => [...props.movies].sort((a, b) => b.revenue - a.revenue)[0] ?? fallbackMovie.value)
const bestEfficiency = computed(() =>
  [...props.movies].sort(
    (a, b) => safeDivide(b.revenue, b.showtimeCount) - safeDivide(a.revenue, a.showtimeCount),
  )[0] ?? fallbackMovie.value,
)

const cards = computed(() => [
  {
    label: 'Period revenue',
    value: formatVnd(totalRevenue.value),
    note: `${props.movies.length} active movies`,
  },
  {
    label: 'Tickets sold',
    value: formatNumber(totalTickets.value),
    note: `${formatNumber(totalShowtimes.value)} showtimes`,
  },
  {
    label: 'Revenue leader',
    value: topMovie.value.shortTitle,
    note: formatVnd(topMovie.value.revenue),
  },
  {
    label: 'Best per showtime',
    value: bestEfficiency.value.shortTitle,
    note: `${formatVnd(safeDivide(bestEfficiency.value.revenue, bestEfficiency.value.showtimeCount))} / show`,
  },
])
</script>

<template>
  <section class="kpi-grid" aria-label="Dashboard key performance indicators">
    <article v-for="card in cards" :key="card.label" class="kpi-card">
      <span>{{ card.label }}</span>
      <strong>{{ card.value }}</strong>
      <small>{{ card.note }} · {{ periodLabel }}</small>
    </article>
  </section>
</template>

<style scoped>
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 1rem;
}

.kpi-card {
  position: relative;
  overflow: hidden;
  padding: 1.25rem;
  border-radius: 28px;
  background:
    radial-gradient(circle at 100% 0%, rgba(255, 181, 80, 0.36), transparent 36%),
    linear-gradient(135deg, #171b26 0%, #25324a 100%);
  color: #fff;
  box-shadow: 0 24px 70px rgba(18, 27, 45, 0.2);
}

.kpi-card span,
.kpi-card small {
  display: block;
  color: rgba(255, 255, 255, 0.68);
  font-size: 0.78rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.kpi-card strong {
  display: block;
  margin: 0.7rem 0 0.45rem;
  color: #fff7e6;
  font-size: clamp(1.45rem, 2.8vw, 2.15rem);
  font-weight: 900;
  letter-spacing: -0.07em;
  line-height: 1;
}

.kpi-card small {
  font-size: 0.76rem;
  letter-spacing: 0;
  text-transform: none;
}

@media (max-width: 980px) {
  .kpi-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 560px) {
  .kpi-grid {
    grid-template-columns: 1fr;
  }
}
</style>
