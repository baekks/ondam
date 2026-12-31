import { useNavigate } from 'react-router-dom'
import { AppLayout } from '../../../shared/layout'
import { StatCard } from '../../../shared/ui'
import { useAuthStore } from '../../../stores/authStore'
import { useLogoutMutation } from '../../auth/api'
import { useMeQuery } from '../api'

// 8단계(대시보드)에서 제대로 채워질 임시 홈 화면. 지금은 로그인·내 정보 조회가 되는지 보여 주는 용도다.
export default function HomePage() {
  const employee = useAuthStore((s) => s.employee)
  const navigate = useNavigate()
  const logoutMutation = useLogoutMutation()
  const meQuery = useMeQuery()

  if (!employee) {
    return null
  }

  function handleLogout() {
    logoutMutation.mutate(undefined, {
      onSettled: () => navigate('/login', { replace: true }),
    })
  }

  return (
    <AppLayout
      pageTitle="대시보드"
      activeKey="dashboard"
      user={{ name: employee.name, department: employee.deptName ?? '-', role: employee.position }}
      onLogout={handleLogout}
    >
      <StatCard
        label="환영해요"
        value={`${employee.name}님`}
        description={`${employee.employeeNo} · ${employee.deptName ?? '-'} · ${employee.position}`}
      />
      <p className="text-body-regular">
        {meQuery.isLoading && 'GET /api/me를 부르는 중이에요...'}
        {meQuery.isError && 'GET /api/me를 부르지 못했어요.'}
        {meQuery.data && `GET /api/me 응답 확인: 역할 ${meQuery.data.role}`}
      </p>
      <p className="text-caption-regular">
        대시보드 화면은 8단계에서 만들어요. 지금은 인증(3단계)이 잘 되는지 확인하는 임시 화면입니다.
      </p>
    </AppLayout>
  )
}
