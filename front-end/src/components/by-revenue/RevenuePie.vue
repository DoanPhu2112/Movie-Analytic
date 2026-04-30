<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { queryByRevenue } from '@/api/services/revenue'
import type { Movie } from '@/api/types/movie'

const movies = ref<Movie[]>([])
const chartRef = ref<HTMLElement | null>(null)
let myChart: echarts.ECharts | null = null
const loading = ref(false)
const error = ref<string | null>(null)
let abortController: AbortController | null = null

let options: echarts.EChartsOption = {
  textStyle: { fontSize: 14 },
  title: { text: 'Movie Revenue', left: 'center', textStyle: { fontSize: 18 } },
  tooltip: { trigger: 'item', textStyle: { fontSize: 14 } },
  series: [{
    type: 'pie',
    radius: '50%',
    label: { fontSize: 14 },
    data: []
  }]
}

function initChart() {
  if (chartRef.value) {
    myChart = echarts.init(chartRef.value)
    myChart.setOption(options)
    window.addEventListener('resize', resizeChart)
  }
}

function resizeChart() {
  myChart?.resize()
}

async function fetchData() {
  loading.value = true
  error.value = null
  abortController = new AbortController()
  try {
    const data = await queryByRevenue(abortController.signal)
    movies.value = data
    const revenues = movies.value.map(m => ({ value: m.revenue, name: m.title.slice(0, 10) })).slice(0, 10) // Shorten titles for display and limit to top 10
    if (myChart) {
      myChart.setOption({
        series: [{
          type: 'pie',
          radius: '50%',
           data: revenues
        }]
      })
    }
  } catch (e: any) {
    if (e.name === 'AbortError') return
    error.value = e.message || 'Failed to load data'
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  initChart()
  fetchData()
})

onBeforeUnmount(() => {
  if (myChart) {
    myChart.dispose()
    myChart = null
  }
  if (abortController) abortController.abort()
  window.removeEventListener('resize', resizeChart)
})

</script>

<template>
  <div ref="chartRef" style="width:100%;height:400px;margin-bottom:16px;"></div>
</template>
