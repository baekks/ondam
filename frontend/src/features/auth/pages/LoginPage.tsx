import { useState, type FormEvent } from 'react'
import { Navigate } from 'react-router-dom'
import RestoringScreen from '../../../app/pages/RestoringScreen'
import { getApiErrorMessage } from '../../../shared/api/client'
import { Button, Input } from '../../../shared/ui'
import { useAuthStore } from '../../../stores/authStore'
import { useLoginMutation } from '../api'
import { AuthBrandPanel } from '../components/AuthBrandPanel'
import styles from './LoginPage.module.css'

// Figma Screens(uD0XQqaJGYHyZyCeomBZvh) "01 로그인". 이메일 칸을 사원번호 칸으로 바꿨다.
export default function LoginPage() {
  const status = useAuthStore((s) => s.status)
  const passwordChangeRequired = useAuthStore((s) => s.passwordChangeRequired)
  const [employeeNo, setEmployeeNo] = useState('')
  const [password, setPassword] = useState('')
  const [rememberMe, setRememberMe] = useState(false)
  const loginMutation = useLoginMutation()

  if (status === 'restoring') {
    return <RestoringScreen />
  }
  if (status === 'authenticated') {
    return <Navigate to={passwordChangeRequired ? '/password-change' : '/'} replace />
  }

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    loginMutation.mutate({ employeeNo, password, rememberMe })
  }

  return (
    <div className={styles.shell}>
      <AuthBrandPanel />
      <div className={styles.formArea}>
        <form className={styles.form} onSubmit={handleSubmit}>
          <div className={styles.heading}>
            <h1 className="text-heading-h1">로그인</h1>
            <p className={`text-body-regular ${styles.subheading}`}>
              회사 계정으로 로그인해 주세요.
            </p>
          </div>

          <Input
            label="사원번호"
            placeholder="예: E20240007"
            value={employeeNo}
            onChange={(e) => setEmployeeNo(e.target.value)}
            autoComplete="username"
            required
          />
          <Input
            label="비밀번호"
            type="password"
            placeholder="비밀번호를 입력해 주세요"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            autoComplete="current-password"
            required
          />

          <label className={`text-label-medium ${styles.rememberRow}`}>
            <input
              type="checkbox"
              checked={rememberMe}
              onChange={(e) => setRememberMe(e.target.checked)}
            />
            로그인 상태 유지
          </label>

          {loginMutation.isError && (
            <p className={`text-label-medium ${styles.error}`}>
              {getApiErrorMessage(loginMutation.error, '로그인에 실패했어요')}
            </p>
          )}

          <Button type="submit" variant="primary" fullWidth disabled={loginMutation.isPending}>
            {loginMutation.isPending ? '로그인 중...' : '로그인'}
          </Button>

          <div className={styles.divider} />

          <p className={`text-caption-regular ${styles.footer}`}>
            계정이 없나요? 인사팀에 문의해 주세요.
          </p>
        </form>
      </div>
    </div>
  )
}
