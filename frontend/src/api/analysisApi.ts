import { apiClient, unwrap } from '@/api/client'
import type { AnalysisResult, PhotoMetrics, SessionInfo, ShareCard } from '@/types/analysis'

export async function createSession(): Promise<SessionInfo> {
  const res = await apiClient.post('/analysis/sessions')
  return unwrap(res)
}

export async function uploadPhoto(sessionId: number, file: File): Promise<PhotoMetrics> {
  const form = new FormData()
  form.append('file', file)
  const res = await apiClient.post(`/analysis/sessions/${sessionId}/photo`, form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
  return unwrap(res)
}

export async function submitQuiz(sessionId: number, answers: { questionId: number; optionId: number }[]): Promise<void> {
  await unwrap(await apiClient.post(`/analysis/sessions/${sessionId}/quiz`, { answers }))
}

export async function runAnalysis(sessionId: number): Promise<AnalysisResult> {
  const res = await apiClient.post(`/analysis/sessions/${sessionId}/analyze`)
  return unwrap(res)
}

export async function getResult(sessionId: number): Promise<AnalysisResult> {
  const res = await apiClient.get(`/analysis/sessions/${sessionId}/result`)
  return unwrap(res)
}

export async function getFortune(sessionId: number): Promise<string> {
  const res = await apiClient.get(`/analysis/sessions/${sessionId}/fortune`)
  const data = unwrap<{ fortune: string }>(res)
  return data.fortune
}

export async function getShareCard(sessionId: number): Promise<ShareCard> {
  const res = await apiClient.get(`/analysis/sessions/${sessionId}/share-card`)
  return unwrap(res)
}
