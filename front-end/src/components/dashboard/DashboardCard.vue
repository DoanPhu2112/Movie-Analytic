<script setup lang="ts">
defineProps<{
  eyebrow?: string
  title: string
  subtitle?: string
  wide?: boolean
}>()
</script>

<template>
  <section class="dashboard-card" :class="{ 'dashboard-card--wide': wide }">
    <div class="dashboard-card__header">
      <span v-if="eyebrow" class="dashboard-card__eyebrow">{{ eyebrow }}</span>
      <h2>{{ title }}</h2>
      <p v-if="subtitle">{{ subtitle }}</p>
    </div>
    <slot />
  </section>
</template>

<style scoped>
.dashboard-card {
  min-width: 0;
  padding: 1.25rem;
  border: 1px solid rgba(20, 24, 35, 0.08);
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: 0 24px 70px rgba(39, 50, 84, 0.1);
  backdrop-filter: blur(22px);
}

.dashboard-card--wide {
  grid-column: 1 / -1;
}

.dashboard-card__header {
  margin-bottom: 1rem;
}

.dashboard-card__eyebrow {
  display: inline-flex;
  margin-bottom: 0.35rem;
  color: #d36b1f;
  font-size: 0.72rem;
  font-weight: 800;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

h2 {
  margin: 0;
  color: #171b26;
  font-size: clamp(1rem, 1.8vw, 1.25rem);
  font-weight: 800;
  letter-spacing: -0.04em;
}

p {
  margin: 0.35rem 0 0;
  color: #687086;
  font-size: 0.9rem;
}
</style>
