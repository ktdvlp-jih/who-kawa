import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { createSession, uploadPhoto } from '@/api/analysisApi'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import type { PhotoMetrics } from '@/types/analysis'

const METRIC_LABELS: Record<keyof PhotoMetrics, string> = {
  cuteness: '귀여움',
  friendliness: '친화력',
  adventure: '모험심',
  madness: '광기',
  appetite: '식탐',
  stressResistance: '스트레스 내성',
}

export default function PhotoUploadPage() {
  const navigate = useNavigate()
  const [preview, setPreview] = useState<string | null>(null)
  const [file, setFile] = useState<File | null>(null)
  const [metrics, setMetrics] = useState<PhotoMetrics | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const onFile = (f: File | null) => {
    setFile(f)
    setMetrics(null)
    setError(null)
    if (f) {
      setPreview(URL.createObjectURL(f))
    } else {
      setPreview(null)
    }
  }

  const onAnalyze = async () => {
    if (!file) return
    setLoading(true)
    setError(null)
    try {
      const session = await createSession()
      sessionStorage.setItem('whoKawaSessionId', String(session.id))
      const result = await uploadPhoto(session.id, file)
      setMetrics(result)
    } catch (e) {
      setError(e instanceof Error ? e.message : '업로드에 실패했습니다.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">사진 업로드</h1>
      <p className="text-slate-600">얼굴 또는 전신 사진을 올려주세요. AI가 가상 지표를 생성합니다.</p>

      <Card>
        <CardContent className="space-y-4 pt-6">
          <input
            type="file"
            accept="image/*"
            onChange={(e) => onFile(e.target.files?.[0] ?? null)}
            className="block w-full text-sm"
          />
          {preview && (
            <img src={preview} alt="preview" className="mx-auto max-h-64 rounded-xl border object-cover" />
          )}
          <Button onClick={onAnalyze} disabled={!file || loading} className="w-full">
            {loading ? '분석 중…' : '사진 분석하기'}
          </Button>
          {error && <p className="text-sm text-red-600">{error}</p>}
        </CardContent>
      </Card>

      {metrics && (
        <Card>
          <CardHeader>
            <CardTitle>가상 지표</CardTitle>
          </CardHeader>
          <CardContent className="space-y-3">
            {(Object.keys(METRIC_LABELS) as (keyof PhotoMetrics)[]).map((key) => (
              <div key={key}>
                <div className="mb-1 flex justify-between text-sm">
                  <span>{METRIC_LABELS[key]}</span>
                  <span className="font-semibold">{metrics[key]}</span>
                </div>
                <div className="h-2 rounded-full bg-slate-100">
                  <div className="h-2 rounded-full bg-violet-500" style={{ width: `${metrics[key]}%` }} />
                </div>
              </div>
            ))}
            <Button className="mt-4 w-full" onClick={() => navigate('/analyze/quiz')}>
              성격 검사로 이동
            </Button>
          </CardContent>
        </Card>
      )}
    </div>
  )
}
