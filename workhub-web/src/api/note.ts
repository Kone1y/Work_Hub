import request from './request'

export interface Note {
  id: number
  title: string
  content: string
  summary: string
  folderId: number | null
  wordCount: number
  createdAt: string
  updatedAt: string
}

export interface NoteFolder {
  id: number
  name: string
  parentId: number | null
  sortOrder: number
}

export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

export function getNotes(params: {
  page: number
  size: number
  folderId?: number
  keyword?: string
  tag?: string
}) {
  return request.get<any, PageResult<Note>>('/notes', { params })
}

export function getNote(id: number) {
  return request.get<any, Note>(`/notes/${id}`)
}

export function createNote(data: {
  title: string
  content: string
  folderId?: number
  tags?: string[]
}) {
  return request.post<any, Note>('/notes', data)
}

export function updateNote(id: number, data: {
  title?: string
  content?: string
  folderId?: number
  tags?: string[]
}) {
  return request.put(`/notes/${id}`, data)
}

export function generateSummary(id: number) {
  return request.post<any, string>(`/notes/${id}/summary`)
}

export function deleteNote(id: number) {
  return request.delete(`/notes/${id}`)
}

export function getNoteTags() {
  return request.get<any, string[]>('/notes/tags')
}

export function getFolders() {
  return request.get<any, NoteFolder[]>('/notes/folders')
}

export function createFolder(name: string, parentId?: number) {
  return request.post<any, NoteFolder>('/notes/folders', { name, parentId })
}

export function deleteFolder(id: number) {
  return request.delete(`/notes/folders/${id}`)
}
