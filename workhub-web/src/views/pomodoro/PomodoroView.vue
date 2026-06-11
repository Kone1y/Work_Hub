<template>
  <div class="pomodoro-view">
    <div class="pomodoro-layout">
      <!-- 左侧：番茄钟计时器 -->
      <div class="timer-section">
        <div class="timer-display">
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
          <el-button type="primary" size="large" @click="handleStart" :disabled="isRunning">
            {{ isRunning ? '进行中...' : '开始' }}
          </el-button>
          <el-button size="large" @click="handleStop" :disabled="!isRunning">结束</el-button>
          <el-button size="large" @click="handleReset">重置</el-button>
        </div>
        <div class="stats-card">
          <h4>今日统计</h4>
          <div class="stats-row">
            <span>专注时间</span>
            <strong>{{ stats.focusMinutes || 0 }} 分钟</strong>
          </div>
          <div class="stats-row">
            <span>完成番茄</span>
            <strong>{{ stats.completedSessions || 0 }} 个</strong>
          </div>
          <div class="stats-row">
            <span>完成任务</span>
            <strong>{{ stats.completedTodos || 0 }} 个</strong>
          </div>
        </div>
      </div>

      <!-- 右侧：待办列表 -->
      <div class="todo-section">
        <div class="todo-header">
          <h3>待办事项</h3>
          <el-button type="primary" size="small" @click="showAddDialog = true">添加任务</el-button>
        </div>
        <div class="todo-list">
          <div v-for="todo in todos" :key="todo.id" class="todo-item">
            <el-checkbox
              :model-value="todo.completed"
              @change="handleToggle(todo.id)"
            />
            <div class="todo-content">
              <span class="todo-title" :class="{ completed: todo.completed }">{{ todo.title }}</span>
              <el-tag size="small" :type="priorityType(todo.priority)">{{ priorityLabel(todo.priority) }}</el-tag>
            </div>
            <el-button link type="danger" size="small" @click="handleDeleteTodo(todo.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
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
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAddTodo">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue'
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
.pomodoro-view { padding: 20px; }
.pomodoro-layout { display: flex; gap: 32px; }
.timer-section { width: 320px; flex-shrink: 0; text-align: center; }
.timer-circle {
  width: 200px; height: 200px; border-radius: 50%;
  border: 6px solid var(--el-color-primary);
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 24px;
}
.timer-time { font-size: 48px; font-weight: bold; font-family: monospace; color: var(--el-color-primary); }
.timer-modes { margin-bottom: 16px; }
.timer-actions { display: flex; gap: 8px; justify-content: center; margin-bottom: 24px; }
.stats-card { text-align: left; border: 1px solid var(--el-border-color-light); border-radius: 8px; padding: 16px; }
.stats-card h4 { margin: 0 0 12px; font-size: 14px; }
.stats-row { display: flex; justify-content: space-between; padding: 6px 0; font-size: 14px; }
.todo-section { flex: 1; }
.todo-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.todo-header h3 { margin: 0; }
.todo-list { border: 1px solid var(--el-border-color-light); border-radius: 8px; padding: 8px; }
.todo-item { display: flex; align-items: center; gap: 12px; padding: 8px; border-radius: 4px; }
.todo-item:hover { background: var(--el-fill-color-light); }
.todo-content { flex: 1; display: flex; align-items: center; gap: 8px; }
.todo-title.completed { text-decoration: line-through; color: var(--el-text-color-secondary); }
</style>
