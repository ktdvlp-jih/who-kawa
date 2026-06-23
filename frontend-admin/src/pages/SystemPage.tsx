import { useQuery } from '@tanstack/react-query'
import { fetchConfigSummary, fetchSystemHealth } from '@/api/adminApi'

export function SystemPage() {
  const health = useQuery({ queryKey: ['admin-health'], queryFn: fetchSystemHealth })
  const config = useQuery({ queryKey: ['admin-config'], queryFn: fetchConfigSummary })

  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <h1 className="text-2xl font-semibold">시스템</h1>
      <section className="rounded-lg border bg-white p-4">
        <h2 className="font-medium">Health</h2>
        <pre className="mt-2 overflow-auto text-xs text-slate-600">
          {JSON.stringify(health.data, null, 2)}
        </pre>
      </section>
      <section className="rounded-lg border bg-white p-4">
        <h2 className="font-medium">Config Summary</h2>
        <pre className="mt-2 overflow-auto text-xs text-slate-600">
          {JSON.stringify(config.data, null, 2)}
        </pre>
      </section>
    </div>
  )
}
