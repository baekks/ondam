// 브라우저 전용 처리(localStorage 등)는 shared/platform 안에만 둔다.
// 나중에 PC(Electron)·모바일(Capacitor) 앱으로 감쌀 때 이 폴더만 바꾸면 되게 하려는 것이다.
const PREFIX = 'ondam:'

/** 기기에 값을 저장한다. 저장 공간이 막혀 있으면 false를 돌려준다. 비밀번호·토큰은 넣지 않는다. */
export function saveLocal(key: string, value: unknown): boolean {
  try {
    localStorage.setItem(PREFIX + key, JSON.stringify(value))
    return true
  } catch {
    return false
  }
}

/** 저장한 값을 읽는다. 없거나 깨졌으면 null. 모양이 맞는지는 쓰는 쪽에서 확인한다. */
export function loadLocal(key: string): unknown {
  try {
    const raw = localStorage.getItem(PREFIX + key)
    return raw === null ? null : JSON.parse(raw)
  } catch {
    return null
  }
}

export function removeLocal(key: string): void {
  try {
    localStorage.removeItem(PREFIX + key)
  } catch {
    // 저장 공간을 못 쓰는 환경이면 지울 것도 없다
  }
}
