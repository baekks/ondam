// 서버 호출의 공통 입구. 401이면 /api/auth/refresh를 한 번 호출한 뒤 원래 요청을 재시도한다.
import axios, { type AxiosError, type InternalAxiosRequestConfig } from 'axios'
import { useAuthStore } from '../../stores/authStore'
import type { RefreshResponse } from '../../features/auth/types'

/** 서버 오류 형식: { "code": "...", "message": "..." } */
export type ApiError = {
  code: string
  message: string
}

export const api = axios.create({
  baseURL: '/api',
  withCredentials: true, // Refresh Token(HttpOnly 쿠키)을 주고받으려면 필요
})

api.interceptors.request.use((config) => {
  const token = useAuthStore.getState().accessToken
  if (token) {
    config.headers.set('Authorization', `Bearer ${token}`)
  }
  return config
})

type RetryableConfig = InternalAxiosRequestConfig & { _retry?: boolean }

let refreshPromise: Promise<string> | null = null

function refreshAccessToken(): Promise<string> {
  refreshPromise ??= axios
    .post<RefreshResponse>('/api/auth/refresh', null, { withCredentials: true })
    .then(({ data }) => {
      useAuthStore.getState().setToken(data.accessToken, data.passwordChangeRequired)
      return data.accessToken
    })
    .finally(() => {
      refreshPromise = null
    })
  return refreshPromise
}

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const original = error.config as RetryableConfig | undefined
    const isAuthEndpoint = original?.url?.startsWith('/auth/')

    if (error.response?.status === 401 && original && !original._retry && !isAuthEndpoint) {
      original._retry = true
      try {
        const accessToken = await refreshAccessToken()
        original.headers.set('Authorization', `Bearer ${accessToken}`)
        return api(original)
      } catch {
        useAuthStore.getState().clear()
      }
    }
    return Promise.reject(error)
  },
)

export function getApiError(error: unknown): ApiError | null {
  if (axios.isAxiosError(error) && error.response) {
    return (error.response.data as ApiError | undefined) ?? null
  }
  return null
}

export function getApiErrorMessage(error: unknown, fallback = '알 수 없는 오류가 났어요'): string {
  return getApiError(error)?.message ?? fallback
}
