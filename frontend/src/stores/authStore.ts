import { create } from 'zustand'
import type { EmployeeSummary } from '../features/auth/types'

// 화면 전체가 쓰는 로그인 정보만 Zustand에 둔다. 서버 데이터는 TanStack Query.
export type AuthStatus = 'restoring' | 'authenticated' | 'unauthenticated'

type AuthState = {
  status: AuthStatus
  accessToken: string | null
  employee: EmployeeSummary | null
  passwordChangeRequired: boolean
  setSession: (
    accessToken: string,
    employee: EmployeeSummary,
    passwordChangeRequired: boolean,
  ) => void
  setToken: (accessToken: string, passwordChangeRequired: boolean) => void
  setPasswordChangeRequired: (value: boolean) => void
  setEmployee: (employee: EmployeeSummary) => void
  clear: () => void
}

export const useAuthStore = create<AuthState>((set) => ({
  status: 'restoring',
  accessToken: null,
  employee: null,
  passwordChangeRequired: false,

  setSession: (accessToken, employee, passwordChangeRequired) =>
    set({ status: 'authenticated', accessToken, employee, passwordChangeRequired }),

  setToken: (accessToken, passwordChangeRequired) =>
    set({ status: 'authenticated', accessToken, passwordChangeRequired }),

  setPasswordChangeRequired: (value) => set({ passwordChangeRequired: value }),

  setEmployee: (employee) => set({ employee }),

  clear: () =>
    set({
      status: 'unauthenticated',
      accessToken: null,
      employee: null,
      passwordChangeRequired: false,
    }),
}))
