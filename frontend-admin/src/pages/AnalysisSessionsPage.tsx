import { useQuery } from '@tanstack/react-query'
import { fetchAnalysisSessions } from '@/api/adminApi'

export function AnalysisSessionsPage() {
  const { data, isLoading } = useQuery({
    queryKey: ['admin-analysis-sessions'],
    queryFn: () => fetchAnalysisSessions({ page: 0, size: 50 }),
  })

  if (isLoading) return <p>불러오는 중…</p>

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-semibold">분석 세션</h1>
      <table className="w-full border-collapse text-sm">
        <thead>
          <tr className="border-b text-left text-slate-500">
            <th className="py-2">ID</th>
            <th>상태</th>
            <th>캐릭터</th>
            <th>사용자</th>
            <th>생성일</th>
          </tr>
        </thead>
        <tbody>
          {(data?.content ?? []).map((s) => (
            <tr key={s.id} className="border-b border-slate-100">
              <td className="py-2">{s.id}</td>
              <td>{s.status}</td>
              <td>{s.primaryCharacter ?? '—'}</td>
              <td>{s.userId ?? '익명'}</td>
              <td>{s.createdAt ?? '—'}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
