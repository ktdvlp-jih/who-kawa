import { apiClient, unwrap } from '@/api/client'
import type { QuizQuestion } from '@/types/analysis'

export async function fetchQuizQuestions(): Promise<QuizQuestion[]> {
  const res = await apiClient.get('/quiz/questions')
  return unwrap(res)
}
