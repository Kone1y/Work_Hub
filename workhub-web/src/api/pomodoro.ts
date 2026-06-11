import request from './request'

export interface Todo {
  id: number
  title: string
  description: string
  priority: string
  dueDate: string | null
  completed: boolean
  completedAt: string | null
  createdAt: string
}

export interface PomodoroSession {
  id: number
  todoId: number | null
  duration: number
  type: string
  completed: boolean
  startedAt: string
  endedAt: string | null
}

export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

export function getTodos(params: { page: number; size: number; completed?: boolean; priority?: string }) {
  return request.get<any, PageResult<Todo>>('/todos', { params })
}

export function createTodo(data: { title: string; description?: string; priority?: string; dueDate?: string }) {
  return request.post<any, Todo>('/todos', data)
}

export function updateTodo(id: number, data: { title?: string; completed?: boolean; priority?: string }) {
  return request.put(`/todos/${id}`, data)
}

export function toggleTodo(id: number) {
  return request.post(`/todos/${id}/toggle`)
}

export function deleteTodo(id: number) {
  return request.delete(`/todos/${id}`)
}

export function startPomodoro(todoId?: number, type: string = 'work') {
  return request.post<any, PomodoroSession>('/pomodoro/start', { todoId, type })
}

export function stopPomodoro(sessionId: number) {
  return request.post<any, PomodoroSession>('/pomodoro/stop', null, { params: { sessionId } })
}

export function getCurrentSession() {
  return request.get<any, PomodoroSession | null>('/pomodoro/current')
}

export function getPomodoroStats(period: string = 'day') {
  return request.get<any, Record<string, number>>('/pomodoro/stats', { params: { period } })
}
