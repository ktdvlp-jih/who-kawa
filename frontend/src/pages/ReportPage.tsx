import { useParams } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { getResult } from '@/api/analysisApi'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'

export default function ReportPage() {
  const { sessionId } = useParams()
  const id = Number(sessionId)
  const { data, isLoading } = useQuery({
    queryKey: ['analysis-result', id],
    queryFn: () => getResult(id),
    enabled: Number.isFinite(id),
  })

  if (isLoading || !data) {
    return <p className="text-slate-600">리포트를 불러오는 중…</p>
  }

  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">AI 연구소 분석 리포트</h1>
      <Card>
        <CardHeader>
          <CardTitle className="text-sm font-normal text-slate-500">WHO-KAWA Research Paper Draft</CardTitle>
        </CardHeader>
        <CardContent>
          <pre className="whitespace-pre-wrap font-sans text-sm leading-relaxed text-slate-800">
            {data.reportText}
          </pre>
        </CardContent>
      </Card>
      <Card>
        <CardHeader>
          <CardTitle>오늘의 치이카와 운세</CardTitle>
        </CardHeader>
        <CardContent>
          <p className="text-slate-700">{data.fortuneText}</p>
        </CardContent>
      </Card>
    </div>
  )
}
