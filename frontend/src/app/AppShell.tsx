import { Outlet, useNavigate } from 'react-router-dom'
import { useLogoutMutation } from '../features/auth/api'
import { AppLayout } from '../shared/layout'
import { useAuthStore } from '../stores/authStore'

// 만든 메뉴만 연결한다. 나머지 메뉴는 해당 단계에서 주소를 추가한다.
const MENU_PATHS: Record<string, string> = {
  dashboard: '/',
  hr: '/hr',
}

type AppShellProps = {
  pageTitle: string
  activeKey: string
}

/** 로그인한 화면이 함께 쓰는 껍데기: 사이드바·상단바와 메뉴 이동, 로그아웃. */
export function AppShell({ pageTitle, activeKey }: AppShellProps) {
  const employee = useAuthStore((s) => s.employee)
  const navigate = useNavigate()
  const logoutMutation = useLogoutMutation()

  if (!employee) {
    return null
  }

  function handleNavigate(key: string) {
    const path = MENU_PATHS[key]
    if (path) navigate(path)
  }

  function handleLogout() {
    logoutMutation.mutate(undefined, {
      onSettled: () => navigate('/login', { replace: true }),
    })
  }

  return (
    <AppLayout
      pageTitle={pageTitle}
      activeKey={activeKey}
      onNavigate={handleNavigate}
      user={{ name: employee.name, department: employee.deptName ?? '-', role: employee.position }}
      onLogout={handleLogout}
    >
      <Outlet />
    </AppLayout>
  )
}
