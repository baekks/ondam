import { useNavigate } from 'react-router-dom'
import { EmptyState } from '../../shared/ui'
import styles from './CenteredPage.module.css'

export default function NoAccessPage() {
  const navigate = useNavigate()
  return (
    <div className={styles.shell}>
      <EmptyState
        type="no-access"
        title="볼 수 있는 권한이 없어요"
        description="관리자에게 권한을 요청해 주세요."
        primaryAction={{ label: '홈으로 가기', onClick: () => navigate('/', { replace: true }) }}
      />
    </div>
  )
}
