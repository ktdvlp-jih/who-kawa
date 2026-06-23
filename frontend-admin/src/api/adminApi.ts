import { apiClient, unwrap } from './client'
import type { AdminSessionSummary, AdminUserSummary, ApiResponse, PageResponse } from '@/types'

export async function fetchUsers(params: Record<string, string | number | undefined>) {
  const res = await apiClient.get<ApiResponse<PageResponse<AdminUserSummary>>>('/admin/users', { params })
  return unwrap(res)
}

export async function patchUser(userId: number, body: Record<string, unknown>) {
  const res = await apiClient.patch<ApiResponse<AdminUserSummary>>(`/admin/users/${userId}`, body)
  return unwrap(res)
}

export async function resetUserPassword(userId: number, newPassword: string) {
  await apiClient.post(`/admin/users/${userId}/reset-password`, { newPassword })
}

export async function fetchAnalysisSessions(params: Record<string, string | number | undefined>) {
  const res = await apiClient.get<ApiResponse<PageResponse<AdminSessionSummary>>>(
    '/admin/analysis-sessions',
    { params },
  )
  return unwrap(res)
}

export async function fetchQuizQuestions() {
  const res = await apiClient.get<ApiResponse<import('@/types').QuizQuestionDto[]>>('/admin/quiz/questions')
  return unwrap(res)
}

export async function fetchSystemHealth() {
  const res = await apiClient.get<ApiResponse<Record<string, unknown>>>('/admin/system/health')
  return unwrap(res)
}

export async function fetchSystemStats() {
  const res = await apiClient.get<
    ApiResponse<{
      userCount: number
      activeUserCount: number
      analysisSessionCount: number
      analyzedSessionCount: number
    }>
  >('/admin/system/stats')
  return unwrap(res)
}

export async function fetchConfigSummary() {
  const res = await apiClient.get<ApiResponse<Record<string, unknown>>>('/admin/system/config-summary')
  return unwrap(res)
}
