<script setup lang="ts">
import { computed, ref } from 'vue'
import DailyTrendChart from '@/components/dashboard/DailyTrendChart.vue'
import HotnessLeaderboard from '@/components/dashboard/HotnessLeaderboard.vue'
import KpiCards from '@/components/dashboard/KpiCards.vue'
import MarketShareDonut from '@/components/dashboard/MarketShareDonut.vue'
import RevenueTicketScatter from '@/components/dashboard/RevenueTicketScatter.vue'
import ShowtimeEfficiencyChart from '@/components/dashboard/ShowtimeEfficiencyChart.vue'
import TimeRangeControls, { type TimeRangeMode } from '@/components/dashboard/TimeRangeControls.vue'
import TopRevenueChart from '@/components/dashboard/TopRevenueChart.vue'
import TopTicketsChart from '@/components/dashboard/TopTicketsChart.vue'
import { getMovieAnalyticsSeed } from '@/data/movieAnalyticsSeed'

const selectedRange = ref<TimeRangeMode>('current-month')
const selectedMonth = ref(new Date().toISOString().slice(0, 7))

function addMonths(date: Date, months: number) {
  return new Date(date.getFullYear(), date.getMonth() + months, date.getDate())
}

function formatTrendDate(date: Date) {
  return `${date.getDate()}/${date.getMonth() + 1}`
}

function buildTrendLabels(start: Date, end: Date) {
  const points = 7
  const startMs = start.getTime()
  const step = (end.getTime() - startMs) / (points - 1)

  return Array.from({ length: points }, (_, index) => {
    const date = new Date(startMs + step * index)
    return formatTrendDate(date)
  })
}

const selectedPeriodLabel = computed(() => {
  if (selectedRange.value === 'current-month') return 'Current month'
  if (selectedRange.value === 'last-6-months') return 'Last 6 months'
  if (selectedRange.value === 'last-12-months') return 'Last 12 months'

  const [year, month] = selectedMonth.value.split('-')
  const date = new Date(Number(year), Number(month) - 1)
  return date.toLocaleDateString('en-US', { month: 'long', year: 'numeric' })
})

const trendLabels = computed(() => {
  const today = new Date()

  if (selectedRange.value === 'current-month') {
    return buildTrendLabels(new Date(today.getFullYear(), today.getMonth(), 1), today)
  }

  if (selectedRange.value === 'last-6-months') {
    return buildTrendLabels(addMonths(today, -5), today)
  }

  if (selectedRange.value === 'last-12-months') {
    return buildTrendLabels(addMonths(today, -11), today)
  }

  const [year, month] = selectedMonth.value.split('-')
  const start = new Date(Number(year), Number(month) - 1, 1)
  const end = new Date(Number(year), Number(month), 0)
  return buildTrendLabels(start, end)
})

const activeMovies = computed(() => getMovieAnalyticsSeed(selectedRange.value))
</script>

<template>
  <main class="dashboard-page">
    <section class="hero">
      <div>
        <span class="hero__eyebrow">Box Office Vietnam · Seed demo</span>
        <h1>Movie analytics cockpit</h1>
      </div>
      <div class="hero__badge">
        <strong>{{ selectedPeriodLabel }}</strong>
        <span>Seed dataset</span>
      </div>
    </section>

    <TimeRangeControls v-model="selectedRange" v-model:selected-month="selectedMonth" />

    <KpiCards :period-label="selectedPeriodLabel" :movies="activeMovies" />

    <section class="dashboard-grid">
      <HotnessLeaderboard :period-label="selectedPeriodLabel" :movies="activeMovies" />
      <MarketShareDonut :movies="activeMovies" />
      <TopRevenueChart :movies="activeMovies" />
      <TopTicketsChart :movies="activeMovies" />
      <RevenueTicketScatter :movies="activeMovies" />
      <ShowtimeEfficiencyChart :movies="activeMovies" />
      <DailyTrendChart :period-label="selectedPeriodLabel" :trend-labels="trendLabels" :movies="activeMovies" />
    </section>
  </main>
</template>

<style scoped>
.dashboard-page {
  width: min(100%, 1440px);
  margin: 0 auto;
  padding: clamp(1rem, 3vw, 2rem);
}

.hero {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 1.5rem;
  align-items: end;
  margin-bottom: 1.25rem;
  padding: clamp(1.5rem, 4vw, 3rem);
  border: 1px solid rgba(20, 24, 35, 0.08);
  border-radius: 36px;
  background:
    radial-gradient(circle at 12% 18%, rgba(255, 187, 105, 0.48), transparent 32%),
    radial-gradient(circle at 92% 0%, rgba(20, 184, 166, 0.22), transparent 28%),
    linear-gradient(135deg, rgba(255, 255, 255, 0.92), rgba(255, 247, 230, 0.82));
  box-shadow: 0 28px 90px rgba(39, 50, 84, 0.12);
}

.hero__eyebrow {
  color: #d36b1f;
  font-size: 0.78rem;
  font-weight: 900;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

h1 {
  max-width: 850px;
  margin: 0.45rem 0 0;
  color: #151821;
  font-size: clamp(2.4rem, 7vw, 5.9rem);
  font-weight: 950;
  letter-spacing: -0.08em;
  line-height: 0.92;
}

p {
  max-width: 760px;
  margin-top: 1rem;
  color: #596173;
  font-size: clamp(1rem, 2vw, 1.18rem);
}

.hero__badge {
  min-width: 150px;
  padding: 1rem;
  border-radius: 24px;
  background: #151821;
  color: #fff7e6;
  text-align: center;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.12);
}

.hero__badge strong,
.hero__badge span {
  display: block;
}

.hero__badge strong {
  font-size: 1.35rem;
  font-weight: 900;
}

.hero__badge span {
  color: rgba(255, 247, 230, 0.68);
  font-size: 0.8rem;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 1rem;
  margin-top: 1rem;
}

@media (max-width: 900px) {
  .hero {
    grid-template-columns: 1fr;
  }

  .hero__badge {
    width: max-content;
  }

  .dashboard-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .dashboard-page {
    padding: 0.75rem;
  }

  .hero {
    border-radius: 28px;
  }
}
</style>
