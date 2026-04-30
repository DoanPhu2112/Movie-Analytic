<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import DashboardCard from './DashboardCard.vue'
import type { MovieAnalyticsSeed } from '@/data/movieAnalyticsSeed'
import { formatNumber, formatVnd, safeDivide } from '@/utils/analyticsFormat'

const props = defineProps<{
  periodLabel: string
  trendLabels: string[]
  movies: MovieAnalyticsSeed[]
}>()

const chartRef = ref<HTMLElement | null>(null)
let chart: echarts.ECharts | null = null

const movies = computed(() => [...props.movies].sort((a, b) => b.revenue - a.revenue).slice(0, 4))
const selectedMovieId = ref<string | null>(null)
const selectedMovie = computed(() => {
  const fallback = movies.value[0] ?? props.movies[0]
  return movies.value.find(movie => movie.id === selectedMovieId.value) ?? fallback
})
const selectedRows = computed(() => {
  if (!selectedMovie.value) return []

  return props.trendLabels.map((label, index) => ({
    label,
    revenue: selectedMovie.value?.dailyRevenue[index] ?? 0,
    tickets: selectedMovie.value?.dailyTickets[index] ?? 0,
    showtimes: selectedMovie.value?.dailyShowtimes[index] ?? 0,
  }))
})

const selectedTotals = computed(() => {
  if (!selectedMovie.value) {
    return { revenue: 0, tickets: 0, showtimes: 0 }
  }

  return {
    revenue: selectedMovie.value.dailyRevenue.reduce((sum, value) => sum + value, 0) * 1_000_000,
    tickets: selectedMovie.value.dailyTickets.reduce((sum, value) => sum + value, 0),
    showtimes: selectedMovie.value.dailyShowtimes.reduce((sum, value) => sum + value, 0),
  }
})

function buildSeries() {
  return movies.value.map(movie => {
    const isSelected = movie.id === selectedMovie.value?.id

    return {
      id: movie.id,
      name: movie.shortTitle,
      type: 'line',
      smooth: true,
      triggerLineEvent: true,
      symbolSize: isSelected ? 10 : 6,
      lineStyle: { width: isSelected ? 5 : 2, opacity: isSelected ? 1 : 0.28 },
      areaStyle: { opacity: isSelected ? 0.12 : 0.02 },
      itemStyle: { opacity: isSelected ? 1 : 0.35 },
      emphasis: { focus: 'series' },
      data: movie.dailyRevenue,
    }
  })
}

function selectMovieByName(name: string) {
  const movie = movies.value.find(item => item.shortTitle === name)
  if (movie) {
    selectedMovieId.value = movie.id
  }
}

function keepAllLegendItemsVisible() {
  const selected = Object.fromEntries(movies.value.map(movie => [movie.shortTitle, true]))
  chart?.setOption({ legend: { selected } })
}

function renderChart() {
  if (!chartRef.value) return

  chart = echarts.init(chartRef.value)
  chart.setOption({
    color: ['#ef4444', '#0f766e', '#2563eb', '#f59e0b'],
    grid: { top: 58, right: 24, bottom: 34, left: 58 },
    legend: { top: 4, textStyle: { color: '#4b5563', fontWeight: 700 } },
    tooltip: { show: false },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: props.trendLabels,
      axisLabel: { color: '#455066', fontWeight: 700 },
      axisTick: { show: false },
    },
    yAxis: {
      type: 'value',
      axisLabel: { formatter: (value: number) => `${value}M` },
      splitLine: { lineStyle: { color: '#edf0f7' } },
    },
    series: buildSeries(),
  })

  chart.on('click', params => {
    if (typeof params.seriesName === 'string') {
      selectMovieByName(params.seriesName)
    }
  })

  chart.on('legendselectchanged', params => {
    if (typeof params === 'object' && params !== null && 'name' in params && typeof params.name === 'string') {
      selectMovieByName(params.name)
      keepAllLegendItemsVisible()
    }
  })
}

function resizeChart() {
  chart?.resize()
}

onMounted(() => {
  selectedMovieId.value = movies.value[0]?.id ?? null
  renderChart()
  window.addEventListener('resize', resizeChart)
})

watch(
  [() => props.trendLabels, movies],
  ([labels, value]) => {
    chart?.setOption({
      xAxis: { data: labels },
      legend: {
        data: value.map(movie => movie.shortTitle),
        selected: Object.fromEntries(value.map(movie => [movie.shortTitle, true])),
      },
      series: buildSeries(),
    })
  },
  { deep: true },
)

watch(selectedMovieId, () => {
  chart?.setOption({ series: buildSeries() })
})

onBeforeUnmount(() => {
  chart?.dispose()
  window.removeEventListener('resize', resizeChart)
})
</script>

<template>
  <DashboardCard
    wide
    eyebrow="Momentum"
    title="Revenue rhythm"
    :subtitle="`${periodLabel} view, spaced by real dates so the trend feels closer to how the business reads time.`"
  >
    <div class="trend-layout">
      <div ref="chartRef" class="chart"></div>

      <aside v-if="selectedMovie" class="detail-panel">
        <div class="detail-panel__header">
          <span>Movie detail</span>
          <h3>{{ selectedMovie.shortTitle }}</h3>
          <p>{{ selectedMovie.director }} · {{ selectedMovie.country }} · {{ selectedMovie.durationMinutes }} min</p>
        </div>

        <div class="detail-stats">
          <article>
            <span>Revenue</span>
            <strong>{{ formatVnd(selectedTotals.revenue) }}</strong>
          </article>
          <article>
            <span>Tickets</span>
            <strong>{{ formatNumber(selectedTotals.tickets) }}</strong>
          </article>
          <article>
            <span>Showtimes</span>
            <strong>{{ formatNumber(selectedTotals.showtimes) }}</strong>
          </article>
          <article>
            <span>Rev / show</span>
            <strong>{{ formatVnd(safeDivide(selectedTotals.revenue, selectedTotals.showtimes)) }}</strong>
          </article>
        </div>

        <div class="daily-table" aria-label="Selected movie daily performance">
          <div class="daily-table__row daily-table__row--head">
            <span>Date</span>
            <span>Revenue</span>
            <span>Tickets</span>
            <span>Shows</span>
          </div>
          <div v-for="row in selectedRows" :key="row.label" class="daily-table__row">
            <span>{{ row.label }}</span>
            <span>{{ formatVnd(row.revenue * 1_000_000) }}</span>
            <span>{{ formatNumber(row.tickets) }}</span>
            <span>{{ formatNumber(row.showtimes) }}</span>
          </div>
        </div>
      </aside>
    </div>
  </DashboardCard>
</template>

<style scoped>
.trend-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.6fr) minmax(300px, 0.8fr);
  gap: 1rem;
  align-items: stretch;
}

.chart {
  width: 100%;
  height: clamp(340px, 48vw, 480px);
}

.detail-panel {
  display: grid;
  align-content: start;
  gap: 1rem;
  min-width: 0;
  padding: 1rem;
  border: 1px solid rgba(23, 27, 38, 0.08);
  border-radius: 24px;
  background: linear-gradient(180deg, rgba(255, 248, 235, 0.92), rgba(255, 255, 255, 0.94));
}

.detail-panel__header span {
  color: #d36b1f;
  font-size: 0.72rem;
  font-weight: 900;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.detail-panel__header h3 {
  margin: 0.15rem 0;
  color: #171b26;
  font-size: clamp(1.3rem, 2.2vw, 1.8rem);
  font-weight: 950;
  letter-spacing: -0.06em;
}

.detail-panel__header p {
  margin: 0;
  color: #687086;
  font-size: 0.86rem;
}

.detail-stats {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.65rem;
}

.detail-stats article {
  padding: 0.75rem;
  border-radius: 16px;
  background: rgba(23, 27, 38, 0.05);
}

.detail-stats span,
.daily-table__row--head {
  color: #687086;
  font-size: 0.72rem;
  font-weight: 800;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.detail-stats strong {
  display: block;
  margin-top: 0.25rem;
  color: #171b26;
  font-size: 1rem;
  font-weight: 900;
}

.daily-table {
  overflow-x: auto;
}

.daily-table__row {
  display: grid;
  grid-template-columns: 0.8fr 1.2fr 1fr 0.8fr;
  gap: 0.75rem;
  min-width: 460px;
  padding: 0.7rem 0;
  border-bottom: 1px solid rgba(23, 27, 38, 0.08);
  color: #25324a;
  font-size: 0.86rem;
}

.daily-table__row:not(.daily-table__row--head) span {
  font-weight: 750;
}

@media (max-width: 860px) {
  .trend-layout {
    grid-template-columns: 1fr;
  }

  .detail-panel {
    border-radius: 22px;
  }
}
</style>
