import { useNavigate } from 'react-router-dom'
import { getApiError, getApiErrorMessage } from '../../../shared/api/client'
import { EmptyState } from '../../../shared/ui'
import { Card } from './Card'

type EmployeeLoadErrorProps = {
  error: unknown
  onRetry: () => void
}

/** 직원 한 명을 못 불러왔을 때. 없는 직원이면 목록으로, 그 밖의 오류면 다시 시도하게 한다. */
export function EmployeeLoadError({ error, onRetry }: EmployeeLoadErrorProps) {
  const navigate = useNavigate()
  const code = getApiError(error)?.code
  const notFound = code === 'EMPLOYEE_NOT_FOUND' || code === 'INVALID_INPUT'

  return (
    <Card>
      {notFound ? (
        <EmptyState
          type="not-found"
          title="직원을 찾을 수 없어요"
          description="주소가 잘못됐거나 없는 직원이에요."
          primaryAction={{ label: '직원 목록으로', onClick: () => navigate('/hr') }}
        />
      ) : (
        <EmptyState
          type="error"
          title="직원 정보를 불러오지 못했어요"
          description={getApiErrorMessage(error, '잠시 후 다시 시도해 주세요')}
          primaryAction={{ label: '다시 시도', onClick: onRetry }}
        />
      )}
    </Card>
  )
}
