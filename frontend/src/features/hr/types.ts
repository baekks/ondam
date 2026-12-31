import type { EmployeeRole } from '../auth/types'

export type EmployeeStatus = 'INVITED' | 'ACTIVE' | 'ON_LEAVE' | 'LOCKED' | 'RESIGNED'
export type EmploymentType = 'REGULAR' | 'CONTRACT' | 'INTERN'
export type PersonnelHistoryType =
  'HIRE' | 'PROBATION_END' | 'DEPT_MOVE' | 'PROMOTION' | 'AWARD' | 'LEAVE_OF_ABSENCE' | 'RESIGN'

export type Department = {
  id: number
  name: string
  employeeCount: number
}

export type EmployeeStats = {
  totalCount: number
  activeCount: number
  onLeaveCount: number
  invitedCount: number
  departments: Department[]
}

export type EmployeeListItem = {
  id: number
  employeeNo: string
  name: string
  email: string
  deptId: number | null
  deptName: string | null
  position: string
  hireDate: string
  phone: string | null
  status: EmployeeStatus
}

export type PageResponse<T> = {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export type PersonnelHistory = {
  id: number
  type: PersonnelHistoryType
  content: string
  effectiveDate: string
}

export type EmployeeDetail = EmployeeListItem & {
  role: EmployeeRole
  employmentType: EmploymentType
  extension: string | null
  workLocation: string | null
  jobDuty: string | null
  manager: { id: number; name: string; position: string } | null
  personnelHistory: PersonnelHistory[]
  /** 7단계(근태·연차)에서 채운다. 지금은 늘 빈 목록 */
  leaveBalances: unknown[]
  /** 10단계(비품)에서 채운다. 지금은 늘 빈 목록 */
  assets: unknown[]
}

export type EmployeeListParams = {
  deptId?: number
  keyword?: string
  status?: EmployeeStatus
  page: number
}

/** 사원번호는 서버가 정해서 응답(EmployeeDetail)에 담아 준다. */
export type CreateEmployeeRequest = {
  name: string
  email: string
  deptId: number
  position: string
  role: EmployeeRole
  employmentType: EmploymentType
  hireDate: string
  initialPassword: string
  managerId?: number
  phone?: string
  extension?: string
  workLocation?: string
}

export type UpdateEmployeeRequest = {
  name: string
  email: string
  deptId: number
  position: string
  employmentType: EmploymentType
  hireDate: string
  managerId?: number
  removeManager: boolean
  phone: string
  extension: string
  workLocation: string
  jobDuty: string
}
