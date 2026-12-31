import type { BadgeTone } from '../../shared/ui'
import { todayInKorea } from '../../shared/utils/date'
import type { EmployeeRole } from '../auth/types'
import type { EmployeeStatus, EmploymentType, PersonnelHistoryType } from './types'

export const EMPLOYMENT_TYPE_LABELS: Record<EmploymentType, string> = {
  REGULAR: '정규직',
  CONTRACT: '계약직',
  INTERN: '인턴',
}

export const ROLE_LABELS: Record<EmployeeRole, string> = {
  MEMBER: '구성원',
  TEAM_LEAD: '팀장',
  ADMIN: '관리자',
}

export const HISTORY_LABELS: Record<PersonnelHistoryType, string> = {
  HIRE: '입사',
  PROBATION_END: '수습 기간 종료',
  DEPT_MOVE: '부서 이동',
  PROMOTION: '직급 변경',
  AWARD: '수상',
  LEAVE_OF_ABSENCE: '휴직',
  RESIGN: '퇴사',
}

export const STATUS_LABELS: Record<EmployeeStatus, string> = {
  ACTIVE: '재직',
  INVITED: '첫 로그인 전',
  ON_LEAVE: '휴직',
  LOCKED: '잠김',
  RESIGNED: '퇴사',
}

const STATUS_TONES: Record<EmployeeStatus, BadgeTone> = {
  ACTIVE: 'success',
  INVITED: 'warning',
  ON_LEAVE: 'neutral',
  LOCKED: 'danger',
  RESIGNED: 'neutral',
}

export const POSITIONS = ['사원', '선임', '매니저', '팀장']

/** 아직 로그인하지 않은 계정은 입사일이 안 됐으면 "입사 예정"으로 보여 준다. */
export function statusBadge(
  status: EmployeeStatus,
  hireDate: string,
): { label: string; tone: BadgeTone } {
  const label =
    status === 'INVITED' && hireDate > todayInKorea() ? '입사 예정' : STATUS_LABELS[status]
  return { label, tone: STATUS_TONES[status] }
}
