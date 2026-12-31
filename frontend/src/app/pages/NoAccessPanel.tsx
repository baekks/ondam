import { useNavigate } from 'react-router-dom'
import { EmptyState } from '../../shared/ui'
import styles from './NoAccessPanel.module.css'

type NoAccessPanelProps = {
  title: string
  description: string
}

// Figma "42 권한 없음". 사이드바는 그대로 두고 본문 자리에만 보여 준다.
export function NoAccessPanel({ title, description }: NoAccessPanelProps) {
  const navigate = useNavigate()
  return (
    <section className={styles.panel}>
      <EmptyState
        type="no-access"
        title={title}
        description={description}
        primaryAction={{ label: '대시보드로 가기', onClick: () => navigate('/') }}
      />
    </section>
  )
}
