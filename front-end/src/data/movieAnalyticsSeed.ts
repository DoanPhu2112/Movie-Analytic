export interface MovieAnalyticsSeed {
  id: string
  title: string
  shortTitle: string
  country: string
  director: string
  durationMinutes: number
  revenue: number
  ticketCount: number
  showtimeCount: number
  growthPercent: number
  posterUrl: string
  dailyRevenue: number[]
  dailyTickets: number[]
  dailyShowtimes: number[]
}

export type SeedScenario = 'current-month' | 'last-6-months' | 'last-12-months' | 'specific-month'
type ScenarioSettings = { revenue: number; tickets: number; showtimes: number; growth: number; trend: number[] }

const baseMovies: MovieAnalyticsSeed[] = [
  {
    id: '16967',
    title: 'Phi Phong: Quy Mau Rung Thieng',
    shortTitle: 'Phi Phong',
    country: 'VN',
    director: 'Do Quoc Trung',
    durationMinutes: 120,
    revenue: 8_722_230_379,
    ticketCount: 87_871,
    showtimeCount: 2_306,
    growthPercent: 22,
    posterUrl: '/api/image?path=%2F1c5XWuA9ETEUZcMAF1ngk0kBNEh.jpg',
    dailyRevenue: [580, 720, 940, 1160, 1500, 1840, 1980],
    dailyTickets: [6100, 7200, 9300, 11200, 14600, 18100, 19371],
    dailyShowtimes: [150, 190, 240, 310, 390, 480, 546],
  },
  {
    id: '17038',
    title: 'Heo Nam Mong',
    shortTitle: 'Heo Nam Mong',
    country: 'VN',
    director: 'Luu Thanh Luan',
    durationMinutes: 103,
    revenue: 7_974_347_889,
    ticketCount: 82_156,
    showtimeCount: 2_656,
    growthPercent: 16,
    posterUrl: '/api/image?path=%2FhXCZxaBPicsJ18So96pqJgM34wN.jpg',
    dailyRevenue: [740, 820, 970, 1110, 1330, 1430, 1574],
    dailyTickets: [7800, 8500, 10200, 11600, 13700, 14800, 15556],
    dailyShowtimes: [260, 310, 360, 420, 500, 580, 626],
  },
  {
    id: '17102',
    title: 'Lat Mat 9: Vong Xoay Dinh Menh',
    shortTitle: 'Lat Mat 9',
    country: 'VN',
    director: 'Ly Hai',
    durationMinutes: 116,
    revenue: 6_318_880_120,
    ticketCount: 63_440,
    showtimeCount: 1_678,
    growthPercent: 34,
    posterUrl: '/api/image?path=%2Flatmat9.jpg',
    dailyRevenue: [280, 430, 620, 840, 1120, 1460, 1568],
    dailyTickets: [2900, 4300, 6300, 8600, 11300, 14800, 15240],
    dailyShowtimes: [90, 130, 190, 250, 310, 350, 358],
  },
  {
    id: '17091',
    title: 'Thanh Pho Ngu Say',
    shortTitle: 'Ngu Say',
    country: 'KR',
    director: 'Park Ji Min',
    durationMinutes: 128,
    revenue: 4_886_900_000,
    ticketCount: 42_310,
    showtimeCount: 1_012,
    growthPercent: 9,
    posterUrl: '/api/image?path=%2Fcitysleep.jpg',
    dailyRevenue: [520, 610, 690, 710, 760, 790, 807],
    dailyTickets: [4300, 5000, 5700, 6100, 6600, 7100, 7510],
    dailyShowtimes: [130, 140, 145, 150, 150, 150, 187],
  },
  {
    id: '17115',
    title: 'Mission Red Tide',
    shortTitle: 'Red Tide',
    country: 'US',
    director: 'Avery Cole',
    durationMinutes: 132,
    revenue: 4_225_100_000,
    ticketCount: 35_020,
    showtimeCount: 830,
    growthPercent: 28,
    posterUrl: '/api/image?path=%2Fredtide.jpg',
    dailyRevenue: [250, 380, 520, 660, 740, 810, 865],
    dailyTickets: [2100, 3100, 4300, 5500, 6100, 6700, 7220],
    dailyShowtimes: [70, 95, 120, 140, 130, 130, 145],
  },
  {
    id: '17144',
    title: 'Ngay Khong Nang',
    shortTitle: 'Khong Nang',
    country: 'VN',
    director: 'Nguyen Minh Anh',
    durationMinutes: 94,
    revenue: 3_118_450_000,
    ticketCount: 36_870,
    showtimeCount: 1_220,
    growthPercent: -4,
    posterUrl: '/api/image?path=%2Fsunless.jpg',
    dailyRevenue: [610, 570, 520, 460, 390, 310, 258],
    dailyTickets: [7200, 6800, 6100, 5400, 4600, 3700, 3070],
    dailyShowtimes: [210, 200, 185, 170, 155, 145, 155],
  },
  {
    id: '17171',
    title: 'The Last Signal',
    shortTitle: 'Last Signal',
    country: 'US',
    director: 'Mira Holden',
    durationMinutes: 109,
    revenue: 2_784_200_000,
    ticketCount: 23_240,
    showtimeCount: 612,
    growthPercent: 12,
    posterUrl: '/api/image?path=%2Flastsignal.jpg',
    dailyRevenue: [210, 260, 330, 410, 490, 530, 554],
    dailyTickets: [1800, 2200, 2700, 3400, 4100, 4500, 4540],
    dailyShowtimes: [55, 70, 80, 90, 100, 105, 112],
  },
  {
    id: '17188',
    title: 'Mua Tren Dinh Nui',
    shortTitle: 'Dinh Nui',
    country: 'VN',
    director: 'Tran Hoang Nam',
    durationMinutes: 101,
    revenue: 2_064_330_000,
    ticketCount: 28_910,
    showtimeCount: 980,
    growthPercent: 18,
    posterUrl: '/api/image?path=%2Fmountainrain.jpg',
    dailyRevenue: [130, 180, 230, 290, 360, 410, 464],
    dailyTickets: [1900, 2500, 3200, 4000, 5100, 5900, 6310],
    dailyShowtimes: [90, 110, 130, 150, 160, 165, 175],
  },
]

const scenarioProfiles: Record<SeedScenario, Record<string, ScenarioSettings>> = {
  'current-month': {
    '16967': { revenue: 1.0, tickets: 1.0, showtimes: 1.0, growth: 22, trend: [0.3, 0.42, 0.55, 0.68, 0.78, 0.9, 1] },
    '17038': { revenue: 0.92, tickets: 0.95, showtimes: 1.08, growth: 16, trend: [0.38, 0.48, 0.6, 0.7, 0.82, 0.91, 1] },
    '17102': { revenue: 1.08, tickets: 1.02, showtimes: 0.96, growth: 34, trend: [0.12, 0.22, 0.36, 0.52, 0.7, 0.88, 1] },
    '17091': { revenue: 0.78, tickets: 0.74, showtimes: 0.82, growth: 9, trend: [0.52, 0.6, 0.68, 0.76, 0.84, 0.93, 1] },
    '17115': { revenue: 0.98, tickets: 0.9, showtimes: 0.88, growth: 28, trend: [0.18, 0.28, 0.42, 0.58, 0.72, 0.87, 1] },
    '17144': { revenue: 0.7, tickets: 0.78, showtimes: 0.92, growth: -4, trend: [1, 0.94, 0.86, 0.76, 0.64, 0.5, 0.38] },
    '17171': { revenue: 0.76, tickets: 0.72, showtimes: 0.74, growth: 12, trend: [0.34, 0.45, 0.56, 0.68, 0.79, 0.9, 1] },
    '17188': { revenue: 0.84, tickets: 0.92, showtimes: 0.86, growth: 18, trend: [0.24, 0.34, 0.48, 0.62, 0.76, 0.9, 1] },
  },
  'last-6-months': {
    '16967': { revenue: 2.7, tickets: 2.5, showtimes: 2.2, growth: 11, trend: [0.18, 0.3, 0.44, 0.56, 0.7, 0.86, 1] },
    '17038': { revenue: 2.2, tickets: 2.3, showtimes: 2.6, growth: 7, trend: [0.28, 0.42, 0.5, 0.62, 0.76, 0.88, 1] },
    '17102': { revenue: 1.35, tickets: 1.3, showtimes: 1.2, growth: 31, trend: [0.02, 0.06, 0.18, 0.36, 0.58, 0.82, 1] },
    '17091': { revenue: 2.9, tickets: 2.55, showtimes: 2.1, growth: -2, trend: [0.48, 0.62, 0.76, 0.9, 1, 0.96, 0.91] },
    '17115': { revenue: 2.4, tickets: 2.0, showtimes: 1.7, growth: 19, trend: [0.1, 0.2, 0.36, 0.52, 0.68, 0.86, 1] },
    '17144': { revenue: 1.8, tickets: 2.1, showtimes: 2.4, growth: -9, trend: [0.82, 0.9, 1, 0.86, 0.7, 0.55, 0.43] },
    '17171': { revenue: 2.1, tickets: 1.75, showtimes: 1.5, growth: 8, trend: [0.22, 0.34, 0.48, 0.62, 0.78, 0.9, 1] },
    '17188': { revenue: 1.2, tickets: 1.6, showtimes: 1.7, growth: 15, trend: [0.2, 0.28, 0.42, 0.58, 0.72, 0.88, 1] },
  },
  'last-12-months': {
    '16967': { revenue: 4.1, tickets: 3.85, showtimes: 3.4, growth: 4, trend: [0.08, 0.18, 0.32, 0.5, 0.7, 0.88, 1] },
    '17038': { revenue: 3.7, tickets: 3.9, showtimes: 4.2, growth: 6, trend: [0.12, 0.26, 0.4, 0.56, 0.72, 0.88, 1] },
    '17102': { revenue: 1.55, tickets: 1.45, showtimes: 1.35, growth: 27, trend: [0, 0.02, 0.06, 0.2, 0.46, 0.78, 1] },
    '17091': { revenue: 4.6, tickets: 4.05, showtimes: 3.5, growth: 1, trend: [0.18, 0.34, 0.52, 0.7, 0.9, 0.98, 1] },
    '17115': { revenue: 4.9, tickets: 4.1, showtimes: 3.25, growth: 12, trend: [0.06, 0.16, 0.3, 0.48, 0.66, 0.84, 1] },
    '17144': { revenue: 2.6, tickets: 3.1, showtimes: 3.6, growth: -12, trend: [0.64, 0.82, 1, 0.9, 0.74, 0.58, 0.4] },
    '17171': { revenue: 3.2, tickets: 2.75, showtimes: 2.2, growth: 3, trend: [0.1, 0.22, 0.38, 0.54, 0.72, 0.9, 1] },
    '17188': { revenue: 1.7, tickets: 2.2, showtimes: 2.3, growth: 10, trend: [0.04, 0.12, 0.24, 0.42, 0.62, 0.84, 1] },
  },
  'specific-month': {
    '16967': { revenue: 0.82, tickets: 0.78, showtimes: 0.74, growth: 10, trend: [0.22, 0.32, 0.45, 0.58, 0.72, 0.88, 1] },
    '17038': { revenue: 1.12, tickets: 1.18, showtimes: 1.2, growth: 19, trend: [0.14, 0.28, 0.44, 0.6, 0.76, 0.9, 1] },
    '17102': { revenue: 0.62, tickets: 0.58, showtimes: 0.55, growth: 6, trend: [0.38, 0.48, 0.56, 0.66, 0.76, 0.88, 1] },
    '17091': { revenue: 1.28, tickets: 1.1, showtimes: 0.95, growth: 13, trend: [0.16, 0.3, 0.48, 0.64, 0.8, 0.92, 1] },
    '17115': { revenue: 0.72, tickets: 0.66, showtimes: 0.6, growth: -3, trend: [0.7, 0.86, 1, 0.92, 0.78, 0.62, 0.48] },
    '17144': { revenue: 1.05, tickets: 1.24, showtimes: 1.18, growth: 21, trend: [0.12, 0.22, 0.38, 0.56, 0.74, 0.9, 1] },
    '17171': { revenue: 0.88, tickets: 0.76, showtimes: 0.68, growth: 8, trend: [0.28, 0.4, 0.52, 0.64, 0.78, 0.9, 1] },
    '17188': { revenue: 1.4, tickets: 1.65, showtimes: 1.38, growth: 33, trend: [0.06, 0.16, 0.3, 0.48, 0.68, 0.86, 1] },
  },
}

export function getMovieAnalyticsSeed(scenario: SeedScenario): MovieAnalyticsSeed[] {
  const profile = scenarioProfiles[scenario]

  return baseMovies.map(movie => {
    const settings = profile[movie.id] ?? scenarioProfiles['current-month'][movie.id] ?? {
      revenue: 1,
      tickets: 1,
      showtimes: 1,
      growth: movie.growthPercent,
      trend: [0.18, 0.32, 0.48, 0.62, 0.76, 0.9, 1],
    }
    const revenue = Math.round(movie.revenue * settings.revenue)
    const ticketCount = Math.round(movie.ticketCount * settings.tickets)
    const showtimeCount = Math.round(movie.showtimeCount * settings.showtimes)

    return {
      ...movie,
      revenue,
      ticketCount,
      showtimeCount,
      growthPercent: settings.growth,
      dailyRevenue: settings.trend.map(point => Math.round((revenue / 1_000_000) * point)),
      dailyTickets: settings.trend.map(point => Math.round(ticketCount * point)),
      dailyShowtimes: settings.trend.map(point => Math.round(showtimeCount * point)),
    }
  })
}
