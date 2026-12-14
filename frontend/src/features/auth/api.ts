import { useMutation } from '@tanstack/react-query'
import { api } from '../../shared/api/client'
import { useAuthStore } from '../../stores/authStore'
import type {
  ChangePasswordRequest,
  EmployeeSummary,
  LoginRequest,
  LoginResponse,
  RefreshResponse,
} from './types'

export async function fetchMe(): Promise<EmployeeSummary> {
  const { data } = await api.get<EmployeeSummary>('/me')
  return data
}

/** 앱이 처음 뜰 때 한 번: refresh 쿠키로 로그인 상태를 복원한다. 실패하면 로그아웃 상태로 둔다. */
export async function restoreSession(): Promise<void> {
  const { setSession, clear } = useAuthStore.getState()
  try {
    const { data } = await api.post<RefreshResponse>('/auth/refresh')
    const employee = await fetchMe()
    setSession(data.accessToken, employee, data.passwordChangeRequired)
  } catch {
    clear()
  }
}

export function useLoginMutation() {
  const setSession = useAuthStore((s) => s.setSession)
  return useMutation({
    mutationFn: async (payload: LoginRequest) => {
      const { data } = await api.post<LoginResponse>('/auth/login', payload)
      return data
    },
    onSuccess: (data) => setSession(data.accessToken, data.employee, data.passwordChangeRequired),
  })
}

export function useChangePasswordMutation() {
  const setPasswordChangeRequired = useAuthStore((s) => s.setPasswordChangeRequired)
  return useMutation({
    mutationFn: async (payload: ChangePasswordRequest) => {
      await api.patch('/me/password', payload)
    },
    onSuccess: () => setPasswordChangeRequired(false),
  })
}

export function useLogoutMutation() {
  const clear = useAuthStore((s) => s.clear)
  return useMutation({
    mutationFn: async () => {
      await api.post('/auth/logout')
    },
    onSettled: () => clear(),
  })
}
