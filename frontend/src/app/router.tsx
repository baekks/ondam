import type { ReactNode } from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import LoginPage from '../features/auth/pages/LoginPage'
import PasswordChangePage from '../features/auth/pages/PasswordChangePage'
import HomePage from '../features/dashboard/pages/HomePage'
import { useAuthStore } from '../stores/authStore'
import NoAccessPage from './pages/NoAccessPage'
import NotFoundPage from './pages/NotFoundPage'
import RestoringScreen from './pages/RestoringScreen'

// 로그인 전이면 /login, 비밀번호를 아직 안 바꿨으면 /password-change로만 보낸다.
function RequireAuth({ children }: { children: ReactNode }) {
  const status = useAuthStore((s) => s.status)
  const passwordChangeRequired = useAuthStore((s) => s.passwordChangeRequired)

  if (status === 'restoring') {
    return <RestoringScreen />
  }
  if (status === 'unauthenticated') {
    return <Navigate to="/login" replace />
  }
  if (passwordChangeRequired) {
    return <Navigate to="/password-change" replace />
  }
  return <>{children}</>
}

export function AppRouter() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/password-change" element={<PasswordChangePage />} />
        <Route path="/403" element={<NoAccessPage />} />
        <Route
          path="/"
          element={
            <RequireAuth>
              <HomePage />
            </RequireAuth>
          }
        />
        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </BrowserRouter>
  )
}
