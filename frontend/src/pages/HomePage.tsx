import { Link } from 'react-router-dom'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'

export default function HomePage() {
  return (
    <div className="space-y-10 py-8">
      <section className="text-center">
        <p className="text-sm font-medium text-violet-600">Chiikawa Personality Research Lab</p>
        <h1 className="mt-2 text-4xl font-bold tracking-tight text-slate-900 sm:text-5xl">
          치이카와 인격 분석 연구소
        </h1>
        <p className="mx-auto mt-4 max-w-2xl text-lg text-slate-600">
          AI가 당신의 사진과 성격 검사를 분석해, 치이카와 세계관 속 어떤 캐릭터와 가장 유사한지 알려드립니다.
        </p>
        <Link to="/analyze/photo" className="mt-8 inline-block">
          <Button size="lg" className="bg-violet-600 hover:bg-violet-700">
            분석 시작하기
          </Button>
        </Link>
      </section>

      <section className="grid gap-4 sm:grid-cols-3">
        {[
          { step: '01', title: '사진 업로드', desc: 'AI가 귀여움·광기 등 가상 지표를 측정합니다.' },
          { step: '02', title: '성격 검사', desc: '12문항으로 캐릭터 성향 점수를 누적합니다.' },
          { step: '03', title: '연구소 리포트', desc: '진지한(?) 논문 톤으로 결과를 전달합니다.' },
        ].map((item) => (
          <Card key={item.step}>
            <CardHeader>
              <CardTitle className="text-violet-600">{item.step}</CardTitle>
            </CardHeader>
            <CardContent>
              <h3 className="font-semibold text-slate-900">{item.title}</h3>
              <p className="mt-2 text-sm text-slate-600">{item.desc}</p>
            </CardContent>
          </Card>
        ))}
      </section>
    </div>
  )
}
