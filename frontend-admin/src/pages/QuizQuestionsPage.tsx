import { useQuery } from '@tanstack/react-query'
import { fetchQuizQuestions } from '@/api/adminApi'

export function QuizQuestionsPage() {
  const { data, isLoading } = useQuery({
    queryKey: ['admin-quiz-questions'],
    queryFn: fetchQuizQuestions,
  })

  if (isLoading) return <p>불러오는 중…</p>

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-semibold">퀴즈 문항</h1>
      <p className="text-sm text-slate-600">총 {data?.length ?? 0}문항 (시드 데이터)</p>
      <div className="space-y-4">
        {(data ?? []).map((q, idx) => (
          <div key={q.id} className="rounded-lg border border-slate-200 bg-white p-4">
            <h2 className="font-medium">
              Q{idx + 1}. {q.text}
            </h2>
            <ul className="mt-2 space-y-1 text-sm text-slate-600">
              {q.options.map((o) => (
                <li key={o.id}>· {o.text}</li>
              ))}
            </ul>
          </div>
        ))}
      </div>
    </div>
  )
}
