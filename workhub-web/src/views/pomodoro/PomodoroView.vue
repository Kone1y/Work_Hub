<template>
  <div class="pomodoro-view">
    <div class="page-title">
      <h1>番茄钟</h1>
    </div>
    <div class="pomodoro-layout">
      <!-- 左侧：番茄钟计时器 -->
      <div class="timer-section">
        <div class="timer-ring">
          <div class="timer-circle">
            <span class="timer-time">{{ formatTime(remainingSeconds) }}</span>
          </div>
        </div>
        <div class="timer-modes">
          <el-radio-group v-model="timerMode" size="small">
            <el-radio-button value="work">工作 25分钟</el-radio-button>
            <el-radio-button value="short_break">短休 5分钟</el-radio-button>
            <el-radio-button value="long_break">长休 15分钟</el-radio-button>
          </el-radio-group>
        </div>
        <div class="timer-actions">
          <ArrowButton text="开始" :disabled="isRunning" @click="handleStart" />
          <JellyButton text="结束" :disabled="!isRunning" @click="handleStop" />
          <JellyButton text="重置" @click="handleReset" />
        </div>
        <div class="hover-cards">
          <div class="hover-card purple">
            <p class="hover-card-main">{{ stats.focusMinutes || 0 }} 分钟</p>
            <p class="hover-card-sub">专注时间</p>
          </div>
          <div class="hover-card pink">
            <p class="hover-card-main">{{ stats.completedSessions || 0 }} 个</p>
            <p class="hover-card-sub">完成番茄</p>
          </div>
          <div class="hover-card green">
            <p class="hover-card-main">{{ stats.completedTodos || 0 }} 个</p>
            <p class="hover-card-sub">完成任务</p>
          </div>
        </div>
      </div>

      <!-- 右侧：待办列表 -->
      <div class="todo-section">
        <div class="todo-header">
          <h3>待办事项</h3>
          <SparkleButton text="添加任务" sm @click="showAddDialog = true" />
        </div>
        <div class="todo-list glass-card">
          <div v-for="todo in todos" :key="todo.id" class="todo-item">
            <el-checkbox
              :model-value="todo.completed"
              @change="handleToggle(todo.id)"
            />
            <div class="todo-content">
              <span class="todo-title" :class="{ completed: todo.completed }">{{ todo.title }}</span>
              <el-tag size="small" :type="priorityType(todo.priority)">{{ priorityLabel(todo.priority) }}</el-tag>
            </div>
            <button class="icon-btn danger" @click="handleDeleteTodo(todo.id)">
              <el-icon><Delete /></el-icon>
            </button>
          </div>
          <el-empty v-if="todos.length === 0" description="暂无待办" />
        </div>
      </div>
    </div>

    <el-dialog v-model="showAddDialog" title="添加任务" width="400px">
      <el-form :model="addForm">
        <el-form-item label="标题">
          <el-input v-model="addForm.title" placeholder="任务标题" />
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="addForm.priority" style="width: 100%">
            <el-option label="高" value="high" />
            <el-option label="中" value="medium" />
            <el-option label="低" value="low" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <JellyButton text="取消" @click="showAddDialog = false" />
        <ArrowButton text="添加" @click="handleAddTodo" />
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import {
  getTodos, createTodo, toggleTodo, deleteTodo,
  startPomodoro, stopPomodoro, getCurrentSession, getPomodoroStats,
  type Todo, type PomodoroSession,
} from '@/api/pomodoro'

const DURATION_MAP: Record<string, number> = { work: 25 * 60, short_break: 5 * 60, long_break: 15 * 60 }

const todos = ref<Todo[]>([])
const timerMode = ref('work')
const remainingSeconds = ref(25 * 60)
const isRunning = ref(false)
const currentSession = ref<PomodoroSession | null>(null)
const stats = ref<Record<string, number>>({})
const showAddDialog = ref(false)
const addForm = ref({ title: '', priority: 'medium' })

let timerInterval: ReturnType<typeof setInterval> | null = null

const duration = computed(() => DURATION_MAP[timerMode.value] || 25 * 60)

watch(timerMode, (newMode) => {
  if (!isRunning.value) {
    remainingSeconds.value = DURATION_MAP[newMode] || 25 * 60
  }
})

function formatTime(seconds: number): string {
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

function priorityType(p: string) {
  return p === 'high' ? 'danger' : p === 'low' ? 'info' : 'warning'
}

function priorityLabel(p: string) {
  return p === 'high' ? '高' : p === 'low' ? '低' : '中'
}

async function fetchTodos() {
  const result = await getTodos({ page: 1, size: 50, completed: false })
  todos.value = result.records
}

async function fetchStats() {
  stats.value = await getPomodoroStats('day')
}

async function fetchCurrentSession() {
  currentSession.value = await getCurrentSession()
  if (currentSession.value) {
    isRunning.value = true
    timerMode.value = currentSession.value.type
    const elapsed = currentSession.value.startedAt
      ? Math.floor((Date.now() - new Date(currentSession.value.startedAt).getTime()) / 1000)
      : 0
    remainingSeconds.value = Math.max(0, duration.value - elapsed)
    startCountdown()
  }
}

function startCountdown() {
  if (timerInterval) clearInterval(timerInterval)
  timerInterval = setInterval(() => {
    if (remainingSeconds.value > 0) {
      remainingSeconds.value--
    } else {
      handleStop()
      ElMessage.success('时间到！')
    }
  }, 1000)
}

function stopCountdown() {
  if (timerInterval) {
    clearInterval(timerInterval)
    timerInterval = null
  }
}

async function handleStart() {
  const session = await startPomodoro(undefined, timerMode.value)
  currentSession.value = session
  remainingSeconds.value = duration.value
  isRunning.value = true
  startCountdown()
}

async function handleStop() {
  if (currentSession.value) {
    await stopPomodoro(currentSession.value.id)
  }
  isRunning.value = false
  currentSession.value = null
  stopCountdown()
  fetchStats()
}

function handleReset() {
  stopCountdown()
  isRunning.value = false
  currentSession.value = null
  remainingSeconds.value = duration.value
}

async function handleAddTodo() {
  if (!addForm.value.title.trim()) {
    ElMessage.warning('请输入任务标题')
    return
  }
  await createTodo({ title: addForm.value.title, priority: addForm.value.priority })
  ElMessage.success('任务已添加')
  showAddDialog.value = false
  addForm.value = { title: '', priority: 'medium' }
  fetchTodos()
}

async function handleToggle(id: number) {
  await toggleTodo(id)
  fetchTodos()
  fetchStats()
}

async function handleDeleteTodo(id: number) {
  await deleteTodo(id)
  fetchTodos()
}

onMounted(() => {
  fetchTodos()
  fetchStats()
  fetchCurrentSession()
})

onUnmounted(() => stopCountdown())
</script>

<style scoped>
.pomodoro-view { padding: 24px; }
.page-title h1 {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 24px;
  background: var(--wh-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.pomodoro-layout { display: flex; gap: 40px; }
.timer-section { width: 320px; flex-shrink: 0; text-align: center; }
.timer-ring {
  width: 200px; height: 200px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 32px;
  background: conic-gradient(from 0deg, rgba(124,58,237,0.2), rgba(236,72,153,0.2), rgba(124,58,237,0.2));
  padding: 3px;
}
.timer-circle {
  width: 100%; height: 100%; border-radius: 50%;
  background: var(--wh-bg-primary);
  display: flex; align-items: center; justify-content: center;
}
.timer-time {
  font-size: 48px; font-weight: 700;
  font-family: 'JetBrains Mono', 'Fira Code', monospace;
  background: var(--wh-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 2px;
}
.timer-modes { margin-bottom: 20px; }
.timer-actions {
  display: flex; gap: 10px; justify-content: center; margin-bottom: 28px;
}
.hover-cards { display: flex; flex-direction: column; gap: 12px; }
.hover-card {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  text-align: center;
  height: 80px;
  width: 100%;
  border-radius: 12px;
  color: #fff;
  cursor: default;
  transition: 400ms;
}
.hover-card.purple { background: linear-gradient(135deg, #7c3aed, #a855f7); }
.hover-card.pink { background: linear-gradient(135deg, #ec4899, #f472b6); }
.hover-card.green { background: linear-gradient(135deg, #22c55e, #34d399); }
.hover-card-main { font-size: 22px; font-weight: 700; margin: 0; }
.hover-card-sub { font-size: 13px; margin: 2px 0 0; opacity: 0.9; }
.hover-card:hover { transform: scale(1.08); }
.hover-cards:hover > .hover-card:not(:hover) {
  filter: blur(8px);
  transform: scale(0.95);
}
.todo-section { flex: 1; }
.todo-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;
}
.todo-header h3 { margin: 0; font-size: 18px; font-weight: 600; color: var(--wh-text-primary); }
.todo-list {
  border: 1px solid var(--wh-border-subtle);
  border-radius: var(--wh-radius-lg);
  padding: 8px;
}
.todo-item {
  display: flex; align-items: center; gap: 12px;
  padding: 12px; border-radius: var(--wh-radius-sm);
  transition: background 0.15s ease;
}
.todo-item:hover { background: var(--wh-bg-card-hover); }
.todo-content { flex: 1; display: flex; align-items: center; gap: 8px; }
.todo-title { color: var(--wh-text-primary); font-size: 14px; }
.todo-title.completed { text-decoration: line-through; color: var(--wh-text-muted); }
.icon-btn {
  background: none; border: none; cursor: pointer; padding: 4px;
  color: var(--wh-text-muted); transition: color 0.15s ease; font-size: 16px;
}
.icon-btn:hover { color: var(--wh-color-red); }

/* Timer Glow Animation */
.timer-ring {
  position: relative;
}
.timer-ring::after {
  content: '';
  position: absolute;
  inset: -6px;
  border-radius: 50%;
  background: conic-gradient(from 0deg, rgba(124,58,237,0.25), rgba(236,72,153,0.25), rgba(124,58,237,0.25));
  filter: blur(12px);
  animation: timer-pulse 3s ease-in-out infinite;
  z-index: -1;
}
@keyframes timer-pulse {
  0%, 100% { opacity: 0.5; transform: scale(1); }
  50% { opacity: 1; transform: scale(1.05); }
}

/* Enhanced Todo Items */
.todo-item {
  position: relative;
  border-left: 3px solid transparent;
  transition: all 0.25s ease;
}
.todo-item:hover {
  border-left-color: var(--wh-color-purple);
  background: rgba(124, 58, 237, 0.08) !important;
  box-shadow: 0 0 16px rgba(124, 58, 237, 0.06);
}

/* Enhanced Todo Header */
.todo-header h3 {
  background: var(--wh-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* Enhanced Todo Panel */
.todo-list {
  border: 1px solid transparent;
  background: linear-gradient(var(--wh-bg-card), var(--wh-bg-card)) padding-box,
              linear-gradient(135deg, rgba(124,58,237,0.15), rgba(236,72,153,0.15)) border-box;
}
</style>
