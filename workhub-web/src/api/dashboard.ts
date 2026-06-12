import request from './request'

export function getDashboard() {
  return request.get<any, Record<string, any>>('/dashboard')
}
