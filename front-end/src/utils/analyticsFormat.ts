export function formatVnd(value: number): string {
  if (value >= 1_000_000_000) {
    return `${(value / 1_000_000_000).toFixed(1)}B VND`
  }

  if (value >= 1_000_000) {
    return `${(value / 1_000_000).toFixed(0)}M VND`
  }

  return `${value.toLocaleString('en-US')} VND`
}

export function formatNumber(value: number): string {
  return value.toLocaleString('en-US')
}

export function formatPercent(value: number): string {
  return `${value.toFixed(1)}%`
}

export function safeDivide(numerator: number, denominator: number): number {
  return denominator === 0 ? 0 : numerator / denominator
}
