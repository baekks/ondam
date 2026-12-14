import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './styles/tokens.css'
import './styles/global.css'
import App from './app/App.tsx'
import { restoreSession } from './features/auth/api'

// 앱 시작 시 딱 한 번: refresh 쿠키로 로그인 상태를 복원한다.
// (컴포넌트 이펙트 대신 모듈 최상단에서 호출해 StrictMode 이중 실행으로 인한 토큰 교체 경합을 피한다.)
restoreSession()

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
