import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { submitQuiz } from '@/api/analysisApi'
import { fetchQuizQuestions } from '@/api/quizApi'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'

export default function QuizPage() {
  const navigate = useNavigate()
  const sessionId = Number(sessionStorage.getItem('whoKawaSessionId'))
  const { data: questions = [], isLoading } = useQuery({
    queryKey: ['quiz-questions'],
    queryFn: fetchQuizQuestions,
  })
  const [answers, setAnswers] = useState<Record<number, number>>({})
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    if (!sessionId) navigate('/analyze/photo')
  }, [sessionId, navigate])

  const onSubmit = async () => {
    if (!sessionId || questions.length === 0) return
    const payload = questions
      .filter((q) => answers[q.id])
      .map((q) => ({ questionId: q.id, optionId: answers[q.id] }))
    if (payload.length < questions.length) return
    setSubmitting(true)
    try {
      await submitQuiz(sessionId, payload)
      navigate('/analyze/loading')
    } finally {
      setSubmitting(false)
    }
  }

  if (isLoading) return <p className="text-slate-600">문항을 불러오는 중…</p>

  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">치이카와 성격 검사</h1>
      {questions.map((q, idx) => (
        <Card key={q.id}>
          <CardHeader>
            <CardTitle className="text-base">
              Q{idx + 1}. {q.text}
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-2">
            {q.options.map((opt) => (
              <label
                key={opt.id}
                className={`flex cursor-pointer items-center gap-3 rounded-lg border p-3 text-sm ${
                  answers[q.id] === opt.id ? 'border-violet-500 bg-violet-50' : 'border-slate-200'
                }`}
              >
                <input
                  type="radio"
                  name={`q-${q.id}`}
                  checked={answers[q.id] === opt.id}
                  onChange={() => setAnswers((prev) => ({ ...prev, [q.id]: opt.id }))}
                />
                {opt.text}
              </label>
            ))}
          </CardContent>
        </Card>
      ))}
      <Button
        className="w-full"
        disabled={submitting || Object.keys(answers).length < questions.length}
        onClick={onSubmit}
      >
        {submitting ? '제출 중…' : '분석 요청하기'}
      </Button>
    </div>
  )
}
