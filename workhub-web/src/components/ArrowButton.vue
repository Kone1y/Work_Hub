<template>
  <button class="btn-arrow" :class="{ sm, danger, loading: loading }" :disabled="disabled || loading" @click="$emit('click', $event)">
    <span>{{ loading ? loadingText || '处理中...' : text }}</span>
    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 66 43">
      <polygon points="39.58,4.46 44.11,0 66,21.5 44.11,43 39.58,38.54 56.94,21.5"></polygon>
      <polygon points="19.79,4.46 24.32,0 46.21,21.5 24.32,43 19.79,38.54 37.15,21.5"></polygon>
      <polygon points="0,4.46 4.53,0 26.42,21.5 4.53,43 0,38.54 17.36,21.5"></polygon>
    </svg>
  </button>
</template>

<script setup lang="ts">
defineProps<{
  text: string
  loading?: boolean
  loadingText?: string
  disabled?: boolean
  sm?: boolean
  danger?: boolean
}>()

defineEmits<{
  click: [e: MouseEvent]
}>()
</script>

<style scoped>
.btn-arrow {
  --main-size: 0.875rem;
  --color-text: #ffffff;
  --color-background: #ff135a;
  --color-background-hover: #ff1472;
  --color-outline: rgba(255, 20, 90, 0.25);
  --color-shadow: rgba(0, 0, 0, 0.25);
  cursor: pointer;
  display: inline-flex;
  justify-content: center;
  align-items: center;
  text-decoration: none;
  border: none;
  border-radius: calc(var(--main-size) * 100);
  padding: 0.5em 0.6em 0.5em 1em;
  font-family: "Inter", system-ui, sans-serif;
  font-weight: 600;
  font-size: var(--main-size);
  color: var(--color-text);
  background: var(--color-background);
  box-shadow: 0 0 0.2em 0 var(--color-background);
  transition: 1s;
  white-space: nowrap;
}
.btn-arrow:active { transform: scale(0.95); }
.btn-arrow:hover {
  outline: 0.1em solid transparent;
  outline-offset: 0.2em;
  box-shadow: 0 0 1em 0 var(--color-background);
  animation: arrow-ripple 1s linear infinite, arrow-colorize 1s infinite;
  transition: 0.5s;
}
.btn-arrow:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
  animation: none;
}
.btn-arrow span { margin-right: 0.3em; transition: 0.5s; }
.btn-arrow:hover span { text-shadow: 5px 5px 5px var(--color-shadow); }
.btn-arrow:active span { text-shadow: none; }
.btn-arrow svg {
  height: 0.8em;
  fill: var(--color-text);
  margin-right: -0.16em;
  position: relative;
  transition: 0.5s;
}
.btn-arrow:hover svg {
  margin-right: 0.66em;
  transition: 0.5s;
  filter: drop-shadow(5px 5px 2.5px var(--color-shadow));
}
.btn-arrow:active svg { filter: none; }
.btn-arrow svg polygon:nth-child(1) { transition: 0.4s; transform: translateX(-60%); }
.btn-arrow svg polygon:nth-child(2) { transition: 0.5s; transform: translateX(-30%); }
.btn-arrow:hover svg polygon:nth-child(1) { transform: translateX(0%); animation: arrow-opacity 1s infinite 0.6s; }
.btn-arrow:hover svg polygon:nth-child(2) { transform: translateX(0%); animation: arrow-opacity 1s infinite 0.4s; }
.btn-arrow:hover svg polygon:nth-child(3) { animation: arrow-opacity 1s infinite 0.2s; }

.btn-arrow.sm {
  --main-size: 0.8rem;
  padding: 0.4em 0.5em 0.4em 0.8em;
}
.btn-arrow.danger {
  --color-background: #ef4444;
  --color-background-hover: #f87171;
  --color-outline: rgba(239, 68, 68, 0.25);
}

@keyframes arrow-opacity {
  0% { opacity: 1; }
  50% { opacity: 0; }
  100% { opacity: 1; }
}
@keyframes arrow-colorize {
  0% { background: var(--color-background); }
  50% { background: var(--color-background-hover); }
  100% { background: var(--color-background); }
}
@keyframes arrow-ripple {
  0% { outline: 0em solid transparent; outline-offset: -0.1em; }
  50% { outline: 0.2em solid var(--color-outline); outline-offset: 0.2em; }
  100% { outline: 0.4em solid transparent; outline-offset: 0.4em; }
}
</style>
