import type { ReactNode } from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import EmployeeCreatePage from '../features/hr/pages/EmployeeCreatePage'
import EmployeeDetailPage from '../features/hr/pages/EmployeeDetailPage'
import EmployeeEditPage from '../features/hr/pages/EmployeeEditPage'
import EmployeeListPage from '../features/hr/pages/EmployeeListPage'
import LoginPage from '../features/auth/pages/LoginPage'
import PasswordChangePage from '../features/auth/pages/PasswordChangePage'
import HomePage from '../features/dashboard/pages/HomePage'
import { useAuthStore } from '../stores/authStore'
import { AppShell } from './AppShell'
import { NoAccessPanel } from './pages/NoAccessPanel'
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

// 화면에서만 막는 것이다. 실제 차단은 서버의 @PreAuthorize가 한다.
function RequireAdmin({
  title,
  description,
  children,
}: {
  title: string
  description: string
  children: ReactNode
}) {
  const role = useAuthStore((s) => s.employee?.role)
  return role === 'ADMIN' ? (
    <>{children}</>
  ) : (
    <NoAccessPanel title={title} description={description} />
  )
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
              <AppShell pageTitle="대시보드" activeKey="dashboard" />
            </RequireAuth>
          }
        >
          <Route index element={<HomePage />} />
        </Route>
        <Route
          path="/hr"
          element={
            <RequireAuth>
              <AppShell pageTitle="인사관리" activeKey="hr" />
            </RequireAuth>
          }
        >
          <Route index element={<EmployeeListPage />} />
          <Route
            path="employees/new"
            element={
              <RequireAdmin
                title="직원을 추가할 권한이 없어요"
                description="직원 추가는 관리자만 할 수 있어요. 필요하면 인사팀에 문의해 주세요."
              >
                <EmployeeCreatePage />
              </RequireAdmin>
            }
          />
          <Route path="employees/:id" element={<EmployeeDetailPage />} />
          <Route
            path="employees/:id/edit"
            element={
              <RequireAdmin
                title="직원 정보를 수정할 권한이 없어요"
                description="직원 정보 수정은 관리자만 할 수 있어요. 필요하면 인사팀에 문의해 주세요."
              >
                <EmployeeEditPage />
              </RequireAdmin>
            }
          />
        </Route>
        {/* 문서의 정식 주소는 /hr/employees/new. 짧은 주소로 와도 같은 화면으로 보낸다. */}
        <Route path="/employees/new" element={<Navigate to="/hr/employees/new" replace />} />
        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </BrowserRouter>
  )
}
