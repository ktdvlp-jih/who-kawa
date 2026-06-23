import { useParams } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { getShareCard } from '@/api/analysisApi'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'

export default function SharePage() {
  const { sessionId } = useParams()
  const id = Number(sessionId)
  const { data, isLoading } = useQuery({
    queryKey: ['share-card', id],
    queryFn: () => getShareCard(id),
    enabled: Number.isFinite(id),
  })

  const onShare = async () => {
    if (!data) return
    const text = data.shareText
    if (navigator.share) {
      await navigator.share({ title: '치이카와 인격 분석', text })
    } else {
      await navigator.clipboard.writeText(text)
      alert('공유 문구가 클립보드에 복사되었습니다.')
    }
  }

  if (isLoading || !data) {
    return <p className="text-slate-600">공유 카드를 준비하는 중…</p>
  }

  return (
    <div className="mx-auto max-w-md space-y-6">
      <Card className="border-violet-300 bg-gradient-to-b from-violet-50 to-white">
        <CardHeader className="text-center">
          <div className="text-6xl">{data.emoji}</div>
          <CardTitle>{data.primaryDisplayName}형</CardTitle>
          <p className="text-sm text-slate-600">{data.tagline}</p>
        </CardHeader>
        <CardContent className="space-y-2 text-sm">
          {data.similarities.slice(0, 3).map((s) => (
            <div key={s.character} className="flex justify-between">
              <span>{s.displayName}</span>
              <span className="font-semibold">{s.percent}%</span>
            </div>
          ))}
        </CardContent>
      </Card>
      <Button className="w-full" onClick={onShare}>
        SNS 공유 / 복사
      </Button>
    </div>
  )
}
