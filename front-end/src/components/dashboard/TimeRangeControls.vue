<script setup lang="ts">
export type TimeRangeMode = 'current-month' | 'last-6-months' | 'last-12-months' | 'specific-month'

defineProps<{
  modelValue: TimeRangeMode
  selectedMonth: string
}>()

const emit = defineEmits<{
  'update:modelValue': [value: TimeRangeMode]
  'update:selectedMonth': [value: string]
}>()

const options: Array<{ value: TimeRangeMode; label: string; note: string }> = [
  { value: 'current-month', label: 'Current month', note: 'Live month-to-date' },
  { value: 'last-6-months', label: 'Last 6 months', note: 'Recent half-year trend' },
  { value: 'last-12-months', label: 'Last 12 months', note: 'Year-long performance' },
  { value: 'specific-month', label: 'Specific month', note: 'Pick any month' },
]
</script>

<template>
  <section class="time-range" aria-label="Dashboard time range selector">
    <label class="time-range__dropdown">
      <span>Time range</span>
      <select
        :value="modelValue"
        @change="emit('update:modelValue', ($event.target as HTMLSelectElement).value as TimeRangeMode)"
      >
        <option v-for="option in options" :key="option.value" :value="option.value">
          {{ option.label }}
        </option>
      </select>
    </label>

    <div class="time-range__options">
      <button
        v-for="option in options"
        :key="option.value"
        type="button"
        :class="{ active: modelValue === option.value }"
        @click="emit('update:modelValue', option.value)"
      >
        <strong>{{ option.label }}</strong>
        <span>{{ option.note }}</span>
      </button>
    </div>

    <label v-if="modelValue === 'specific-month'" class="month-picker">
      <span>Month</span>
      <input
        type="month"
        :value="selectedMonth"
        @input="emit('update:selectedMonth', ($event.target as HTMLInputElement).value)"
      />
    </label>
  </section>
</template>

<style scoped>
.time-range {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 1rem;
  align-items: stretch;
  margin: 1rem 0;
}

.time-range__options {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0.75rem;
}

button,
.time-range__dropdown,
.month-picker {
  border: 1px solid rgba(20, 24, 35, 0.08);
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.78);
  box-shadow: 0 18px 50px rgba(39, 50, 84, 0.08);
}

button {
  cursor: pointer;
  padding: 0.9rem 1rem;
  color: #25324a;
  text-align: left;
  transition:
    transform 0.2s ease,
    border-color 0.2s ease,
    background 0.2s ease;
}

.time-range__dropdown {
  display: none;
  padding: 0.75rem 0.9rem;
}

button:hover,
button.active {
  border-color: rgba(211, 107, 31, 0.42);
  background: linear-gradient(135deg, #171b26, #2d3a55);
  color: #fff7e6;
  transform: translateY(-2px);
}

button strong,
button span,
.time-range__dropdown span,
.month-picker span {
  display: block;
}

button strong {
  font-weight: 900;
}

button span,
.time-range__dropdown span,
.month-picker span {
  margin-top: 0.18rem;
  color: currentColor;
  font-size: 0.76rem;
  opacity: 0.7;
}

.month-picker {
  display: grid;
  min-width: 190px;
  padding: 0.75rem 0.9rem;
}

input,
select {
  width: 100%;
  margin-top: 0.35rem;
  border: 0;
  outline: 0;
  background: transparent;
  color: #171b26;
  font: inherit;
  font-weight: 800;
}

@media (max-width: 980px) {
  .time-range {
    grid-template-columns: 1fr;
  }

  .time-range__options {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .month-picker {
    min-width: 0;
  }
}

@media (max-width: 560px) {
  .time-range__options {
    display: none;
  }

  .time-range__dropdown {
    display: block;
  }
}
</style>
