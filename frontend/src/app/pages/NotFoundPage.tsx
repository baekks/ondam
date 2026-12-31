import { useNavigate } from 'react-router-dom'
import { EmptyState } from '../../shared/ui'
import styles from './CenteredPage.module.css'

export default function NotFoundPage() {
  const navigate = useNavigate()
  return (
    <div className={styles.shell}>
      <EmptyState
        type="not-found"
        title="페이지를 찾을 수 없어요"
        description="주소가 바뀌었거나 없는 페이지예요."
        primaryAction={{ label: '홈으로 가기', onClick: () => navigate('/', { replace: true }) }}
      />
    </div>
  )
}
