import { useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { runAnalysis } from '@/api/analysisApi'

export default function AnalyzingPage() {
  const navigate = useNavigate()
  const sessionId = Number(sessionStorage.getItem('whoKawaSessionId'))

  useEffect(() => {
    if (!sessionId) {
      navigate('/analyze/photo')
      return
    }
    let cancelled = false
    ;(async () => {
      try {
        await runAnalysis(sessionId)
        if (!cancelled) navigate(`/analyze/result/${sessionId}`)
      } catch {
        if (!cancelled) navigate('/analyze/photo')
      }
    })()
    return () => {
      cancelled = true
    }
  }, [sessionId, navigate])

  return (
    <div className="flex min-h-[50vh] flex-col items-center justify-center gap-4 text-center">
      <div className="h-12 w-12 animate-spin rounded-full border-4 border-violet-200 border-t-violet-600" />
      <h1 className="text-xl font-semibold text-slate-900">연구소에서 분석 중입니다…</h1>
      <p className="text-slate-600">사진 지표와 성격 검사를 통합하고 있습니다.</p>
    </div>
  )
}
