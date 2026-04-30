<script setup lang="ts">
import { computed } from 'vue'
import DashboardCard from './DashboardCard.vue'
import type { MovieAnalyticsSeed } from '@/data/movieAnalyticsSeed'
import { formatNumber, formatVnd, safeDivide } from '@/utils/analyticsFormat'

const props = defineProps<{
  periodLabel: string
  movies: MovieAnalyticsSeed[]
}>()

const maxRevenue = computed(() => Math.max(...props.movies.map(movie => movie.revenue), 1))
const maxTickets = computed(() => Math.max(...props.movies.map(movie => movie.ticketCount), 1))
const maxEfficiency = computed(() =>
  Math.max(...props.movies.map(movie => safeDivide(movie.revenue, movie.showtimeCount)), 1),
)
const maxGrowth = computed(() => Math.max(...props.movies.map(movie => Math.max(movie.growthPercent, 0)), 1))

const leaders = computed(() =>
  [...props.movies]
    .map(movie => {
      const efficiency = safeDivide(movie.revenue, movie.showtimeCount)
      const hotness =
        (movie.revenue / maxRevenue.value) * 40 +
        (movie.ticketCount / maxTickets.value) * 30 +
        (efficiency / maxEfficiency.value) * 20 +
        (Math.max(movie.growthPercent, 0) / maxGrowth.value) * 10

      return { ...movie, efficiency, hotness }
    })
    .sort((a, b) => b.hotness - a.hotness)
    .slice(0, 5),
)
</script>

<template>
  <DashboardCard
    eyebrow="Period answer"
    title="Hotness leaderboard"
    :subtitle="`${periodLabel} view, blending revenue, tickets, showtime strength, and recent lift.`"
  >
    <ol class="leaderboard">
      <li v-for="(movie, index) in leaders" :key="movie.id">
        <span class="rank">#{{ index + 1 }}</span>
        <div class="movie">
          <strong>{{ movie.shortTitle }}</strong>
          <small>
            {{ formatVnd(movie.revenue) }} · {{ formatNumber(movie.ticketCount) }} tickets
          </small>
        </div>
        <div class="score">
          <b>{{ movie.hotness.toFixed(1) }}</b>
          <span>score</span>
        </div>
      </li>
    </ol>
  </DashboardCard>
</template>

<style scoped>
.leaderboard {
  display: grid;
  gap: 0.75rem;
  padding: 0;
  list-style: none;
}

li {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr) auto;
  gap: 0.85rem;
  align-items: center;
  padding: 0.85rem;
  border: 1px solid rgba(37, 50, 74, 0.08);
  border-radius: 18px;
  background: linear-gradient(135deg, rgba(255, 251, 235, 0.84), rgba(255, 255, 255, 0.9));
}

.rank {
  display: grid;
  width: 2.35rem;
  height: 2.35rem;
  place-items: center;
  border-radius: 999px;
  background: #171b26;
  color: #fff7e6;
  font-weight: 900;
}

.movie {
  min-width: 0;
}

.movie strong,
.movie small,
.score span {
  display: block;
}

.movie strong {
  overflow: hidden;
  color: #171b26;
  font-weight: 900;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.movie small,
.score span {
  color: #687086;
  font-size: 0.78rem;
}

.score {
  text-align: right;
}

.score b {
  display: block;
  color: #d36b1f;
  font-size: 1.2rem;
  font-weight: 900;
}
</style>
