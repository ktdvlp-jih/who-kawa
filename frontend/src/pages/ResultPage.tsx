import { Link, useParams } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { getResult } from '@/api/analysisApi'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'

export default function ResultPage() {
  const { sessionId } = useParams()
  const id = Number(sessionId)
  const { data, isLoading } = useQuery({
    queryKey: ['analysis-result', id],
    queryFn: () => getResult(id),
    enabled: Number.isFinite(id),
  })

  if (isLoading || !data) {
    return <p className="text-slate-600">결과를 불러오는 중…</p>
  }

  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <Card className="border-violet-200 bg-violet-50">
        <CardHeader className="text-center">
          <div className="text-5xl">{data.emoji}</div>
          <CardTitle className="text-2xl">당신은 {data.primaryDisplayName}형입니다</CardTitle>
        </CardHeader>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>캐릭터 유사도</CardTitle>
        </CardHeader>
        <CardContent className="space-y-3">
          {data.similarities.map((s) => (
            <div key={s.character}>
              <div className="mb-1 flex justify-between text-sm">
                <span>{s.displayName}</span>
                <span>{s.percent}%</span>
              </div>
              <div className="h-2 rounded-full bg-slate-100">
                <div className="h-2 rounded-full bg-violet-500" style={{ width: `${s.percent}%` }} />
              </div>
            </div>
          ))}
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>치이카와 행복 지수</CardTitle>
        </CardHeader>
        <CardContent className="space-y-3">
          {data.happiness.map((h) => (
            <div key={h.label}>
              <div className="mb-1 flex justify-between text-sm">
                <span>{h.label}</span>
                <span>{h.percent}%</span>
              </div>
              <div className="h-2 rounded-full bg-slate-100">
                <div className="h-2 rounded-full bg-pink-400" style={{ width: `${h.percent}%` }} />
              </div>
            </div>
          ))}
        </CardContent>
      </Card>

      <div className="flex flex-wrap gap-3">
        <Link to={`/analyze/report/${id}`}>
          <Button variant="outline">연구소 리포트</Button>
        </Link>
        <Link to={`/analyze/share/${id}`}>
          <Button>결과 공유</Button>
        </Link>
      </div>
    </div>
  )
}
