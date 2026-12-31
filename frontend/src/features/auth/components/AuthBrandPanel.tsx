import { Logo } from '../../../shared/ui'
import styles from './AuthBrandPanel.module.css'

const FEATURES = ['인사관리', '예약관리', '비품관리', '일정관리', '사내메신저']

// Figma 01 로그인 / 25 비밀번호 찾기 화면이 함께 쓰는 왼쪽 브랜드 패널.
export function AuthBrandPanel() {
  return (
    <div className={styles.panel}>
      <div className={styles.logo}>
        <Logo size={36} />
        <span className={styles.logoText}>Ondam</span>
      </div>

      <div className={styles.spacer} />

      <p className={styles.headline}>
        흩어진 회사 일을
        <br />한 곳에서 끝내요
      </p>
      <p className={styles.description}>
        인사, 회의실 예약, 비품, 일정, 메신저까지
        <br />
        사내 업무를 하나의 화면에서 관리하세요.
      </p>
      <div className={styles.features}>
        {FEATURES.map((feature) => (
          <span key={feature} className={styles.chip}>
            {feature}
          </span>
        ))}
      </div>

      <div className={styles.spacer} />

      <p className={styles.copyright}>© 2026 Ondam · 포트폴리오 프로젝트</p>
    </div>
  )
}
