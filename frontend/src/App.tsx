import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { BrowserRouter, Route, Routes } from 'react-router-dom'
import Layout from '@/components/Layout'
import { AuthProvider } from '@/context/AuthContext'
import HomePage from '@/pages/HomePage'
import PhotoUploadPage from '@/pages/PhotoUploadPage'
import QuizPage from '@/pages/QuizPage'
import AnalyzingPage from '@/pages/AnalyzingPage'
import ResultPage from '@/pages/ResultPage'
import ReportPage from '@/pages/ReportPage'
import SharePage from '@/pages/SharePage'
import LoginPage from '@/pages/LoginPage'
import SignupPage from '@/pages/SignupPage'

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 30_000,
      retry: 1,
    },
  },
})

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            <Route element={<Layout />}>
              <Route index element={<HomePage />} />
              <Route path="analyze/photo" element={<PhotoUploadPage />} />
              <Route path="analyze/quiz" element={<QuizPage />} />
              <Route path="analyze/loading" element={<AnalyzingPage />} />
              <Route path="analyze/result/:sessionId" element={<ResultPage />} />
              <Route path="analyze/report/:sessionId" element={<ReportPage />} />
              <Route path="analyze/share/:sessionId" element={<SharePage />} />
              <Route path="login" element={<LoginPage />} />
              <Route path="signup" element={<SignupPage />} />
            </Route>
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </QueryClientProvider>
  )
}
