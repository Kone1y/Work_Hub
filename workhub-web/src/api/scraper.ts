import request from './request'

export interface ScraperTask {
  id: number
  url: string
  extractMode: string
  extractRule: string
  status: string
  resultCount: number
  errorMessage: string
  createdAt: string
  completedAt: string
}

export interface ScraperResult {
  id: number
  taskId: number
  rowIndex: number
  data: Record<string, any>
}

export interface TaskDetail {
  task: ScraperTask
  results: ScraperResult[]
}

export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

export function createScraperTask(url: string, mode: string, rule?: string) {
  return request.post<any, ScraperTask>('/scraper/tasks', { url, mode, rule })
}

export function getScraperTasks(page: number, size: number) {
  return request.get<any, PageResult<ScraperTask>>('/scraper/tasks', { params: { page, size } })
}

export function getScraperTask(id: number) {
  return request.get<any, TaskDetail>(`/scraper/tasks/${id}`)
}

export function deleteScraperTask(id: number) {
  return request.delete(`/scraper/tasks/${id}`)
}
