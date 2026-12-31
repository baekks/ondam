import { useState, type FormEvent } from 'react'
import { Navigate } from 'react-router-dom'
import RestoringScreen from '../../../app/pages/RestoringScreen'
import { getApiErrorMessage } from '../../../shared/api/client'
import { Button, Input } from '../../../shared/ui'
import { useAuthStore } from '../../../stores/authStore'
import { useChangePasswordMutation } from '../api'
import { AuthBrandPanel } from '../components/AuthBrandPanel'
import styles from './PasswordChangePage.module.css'

/**
 * Figma Screens "25 비밀번호 찾기"를 고쳐 쓴 첫 로그인 비밀번호 변경 화면.
 * 이메일로 재설정 링크를 보내는 흐름 대신, 지금 비밀번호 확인 후 바로 바꾸는 폼이다.
 */
export default function PasswordChangePage() {
  const status = useAuthStore((s) => s.status)
  const passwordChangeRequired = useAuthStore((s) => s.passwordChangeRequired)
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [newPasswordConfirm, setNewPasswordConfirm] = useState('')
  const [confirmError, setConfirmError] = useState(false)
  const changePasswordMutation = useChangePasswordMutation()

  if (status === 'restoring') {
    return <RestoringScreen />
  }
  if (status === 'unauthenticated') {
    return <Navigate to="/login" replace />
  }
  if (status === 'authenticated' && !passwordChangeRequired) {
    return <Navigate to="/" replace />
  }

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    if (newPassword !== newPasswordConfirm) {
      setConfirmError(true)
      return
    }
    setConfirmError(false)
    changePasswordMutation.mutate({ currentPassword, newPassword })
  }

  return (
    <div className={styles.shell}>
      <AuthBrandPanel />
      <div className={styles.formArea}>
        <form className={styles.form} onSubmit={handleSubmit}>
          <div className={styles.heading}>
            <h1 className="text-heading-h1">첫 로그인 비밀번호 변경</h1>
            <p className={`text-body-regular ${styles.subheading}`}>
              계정을 안전하게 쓰려면 비밀번호를 먼저 바꿔야 해요.
            </p>
          </div>

          <Input
            label="지금 비밀번호"
            type="password"
            placeholder="인사팀에서 받은 초기 비밀번호"
            value={currentPassword}
            onChange={(e) => setCurrentPassword(e.target.value)}
            autoComplete="current-password"
            required
          />
          <Input
            label="새 비밀번호"
            type="password"
            placeholder="8자 이상, 영문·숫자·특수문자 포함"
            value={newPassword}
            onChange={(e) => setNewPassword(e.target.value)}
            autoComplete="new-password"
            required
          />
          <Input
            label="새 비밀번호 확인"
            type="password"
            placeholder="새 비밀번호를 다시 입력해 주세요"
            value={newPasswordConfirm}
            onChange={(e) => setNewPasswordConfirm(e.target.value)}
            autoComplete="new-password"
            required
          />

          {confirmError && (
            <p className={`text-label-medium ${styles.error}`}>새 비밀번호와 확인이 서로 달라요</p>
          )}
          {changePasswordMutation.isError && (
            <p className={`text-label-medium ${styles.error}`}>
              {getApiErrorMessage(changePasswordMutation.error, '비밀번호를 바꾸지 못했어요')}
            </p>
          )}

          <Button
            type="submit"
            variant="primary"
            fullWidth
            disabled={changePasswordMutation.isPending}
          >
            {changePasswordMutation.isPending ? '바꾸는 중...' : '비밀번호 바꾸기'}
          </Button>

          <div className={styles.note}>
            <p className="text-body-regular">비밀번호를 잊었다면 인사팀에 문의하세요.</p>
          </div>
        </form>
      </div>
    </div>
  )
}
