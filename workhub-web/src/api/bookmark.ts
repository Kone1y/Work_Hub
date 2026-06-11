import request from './request'

export interface Bookmark {
  id: number
  url: string
  title: string
  description: string
  faviconUrl: string
  isStarred: boolean
  createdAt: string
}

export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

export function getBookmarks(params: {
  page: number
  size: number
  keyword?: string
  tag?: string
}) {
  return request.get<any, PageResult<Bookmark>>('/bookmarks', { params })
}

export function createBookmark(url: string, tags?: string[]) {
  return request.post<any, Bookmark>('/bookmarks', { url, tags })
}

export function deleteBookmark(id: number) {
  return request.delete(`/bookmarks/${id}`)
}

export function toggleStar(id: number) {
  return request.post(`/bookmarks/${id}/star`)
}

export function getTags() {
  return request.get<any, string[]>('/bookmarks/tags')
}
