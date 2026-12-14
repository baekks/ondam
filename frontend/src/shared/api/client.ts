// 서버 호출의 공통 입구. 로그인 단계에서 Axios와 토큰 붙이기, 401 갱신으로 바꿀 예정입니다.

/** 서버 오류 형식: { "code": "...", "message": "..." } */
export type ApiError = {
  code: string
  message: string
}

export async function apiGet<T>(path: string): Promise<T> {
  const res = await fetch(`/api${path}`, {
    headers: { Accept: 'application/json' },
  })
  if (!res.ok) {
    const error = (await res.json().catch(() => null)) as ApiError | null
    throw new Error(error?.message ?? `요청 실패 (${res.status})`)
  }
  return (await res.json()) as T
}
