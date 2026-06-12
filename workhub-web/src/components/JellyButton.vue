<template>
  <button class="btn-jelly" :class="{ sm, danger, loading: loading }" :disabled="disabled || loading" @click="$emit('click', $event)">
    <span v-if="loading">{{ loadingText || '处理中...' }}</span>
    <span v-else><slot>{{ text }}</slot></span>
  </button>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  text?: string
  loading?: boolean
  loadingText?: string
  disabled?: boolean
  sm?: boolean
  danger?: boolean
}>(), {
  text: '',
})

defineEmits<{
  click: [e: MouseEvent]
}>()
</script>

<style scoped>
.btn-jelly {
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0 1.5em;
  height: 42px;
  border-radius: 9999px;
  border: none;
  font-family: "Inter", system-ui, sans-serif;
  font-weight: 600;
  font-size: 0.875rem;
  color: white;
  background-color: rgb(151, 95, 255);
  box-shadow:
    0px 10px 10px rgb(210, 187, 253) inset,
    0px 5px 10px rgba(5, 5, 5, 0.212),
    0px -10px 10px rgb(124, 54, 255) inset;
  transition: box-shadow 0.15s ease;
  white-space: nowrap;
  position: relative;
}
.btn-jelly::before {
  width: 70%;
  height: 2px;
  position: absolute;
  background-color: rgba(250, 250, 250, 0.678);
  content: "";
  filter: blur(1px);
  top: 7px;
  border-radius: 50%;
}
.btn-jelly::after {
  width: 70%;
  height: 2px;
  position: absolute;
  background-color: rgba(250, 250, 250, 0.137);
  content: "";
  filter: blur(1px);
  bottom: 7px;
  border-radius: 50%;
}
.btn-jelly:hover { animation: jello-horizontal 0.9s both; }
.btn-jelly:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  animation: none;
}
.btn-jelly:active { transform: scale(0.95); }

.btn-jelly.sm {
  height: 32px;
  font-size: 0.8rem;
  padding: 0 1em;
  border-radius: 9999px;
}
.btn-jelly.danger {
  background-color: #ef4444;
  box-shadow:
    0px 10px 10px rgba(248, 113, 113, 0.3) inset,
    0px 5px 10px rgba(5, 5, 5, 0.212),
    0px -10px 10px rgba(220, 38, 38, 0.4) inset;
}

@keyframes jello-horizontal {
  0% { transform: scale3d(1, 1, 1); }
  30% { transform: scale3d(1.25, 0.75, 1); }
  40% { transform: scale3d(0.75, 1.25, 1); }
  50% { transform: scale3d(1.15, 0.85, 1); }
  65% { transform: scale3d(0.95, 1.05, 1); }
  75% { transform: scale3d(1.05, 0.95, 1); }
  100% { transform: scale3d(1, 1, 1); }
}
</style>
