import { requestJson } from '../http'
import type { Movie } from '../types/movie'

export function queryByTicketCount(signal?: AbortSignal): Promise<Movie[]> {
  return requestJson<Movie[]>('/analytics/by-ticket-count', { signal })
}