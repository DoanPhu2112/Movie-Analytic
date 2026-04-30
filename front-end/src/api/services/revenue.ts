import { requestJson } from '../http'
import type { Movie } from '../types/movie'

export function queryByRevenue(signal?: AbortSignal): Promise<Movie[]> {
  return requestJson<Movie[]>('/analytics/by-revenue', { signal })
}