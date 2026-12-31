import type { EmployeeRole } from '../auth/types'
import type {
  CreateEmployeeRequest,
  EmployeeDetail,
  EmploymentType,
  UpdateEmployeeRequest,
} from './types'

/** 입력 칸의 값은 모두 글자다. 고르지 않은 칸은 빈 글자. */
export type EmployeeFormValues = {
  employeeNo: string
  name: string
  email: string
  phone: string
  initialPassword: string
  deptId: string
  position: string
  managerId: string
  hireDate: string
  workLocation: string
  extension: string
  jobDuty: string
  employmentType: EmploymentType
  role: EmployeeRole
}

export const EMPTY_FORM: EmployeeFormValues = {
  employeeNo: '',
  name: '',
  email: '',
  phone: '',
  initialPassword: '',
  deptId: '',
  position: '사원',
  managerId: '',
  hireDate: '',
  workLocation: '',
  extension: '',
  jobDuty: '',
  employmentType: 'REGULAR',
  role: 'MEMBER',
}

export function fromEmployee(employee: EmployeeDetail): EmployeeFormValues {
  return {
    employeeNo: employee.employeeNo,
    name: employee.name,
    email: employee.email,
    phone: employee.phone ?? '',
    initialPassword: '',
    deptId: employee.deptId === null ? '' : String(employee.deptId),
    position: employee.position,
    managerId: employee.manager === null ? '' : String(employee.manager.id),
    hireDate: employee.hireDate,
    workLocation: employee.workLocation ?? '',
    extension: employee.extension ?? '',
    jobDuty: employee.jobDuty ?? '',
    employmentType: employee.employmentType,
    role: employee.role,
  }
}

export function toCreateRequest(values: EmployeeFormValues): CreateEmployeeRequest {
  return {
    employeeNo: values.employeeNo,
    name: values.name,
    email: values.email,
    deptId: Number(values.deptId),
    position: values.position,
    role: values.role,
    employmentType: values.employmentType,
    hireDate: values.hireDate,
    initialPassword: values.initialPassword,
    managerId: values.managerId ? Number(values.managerId) : undefined,
    phone: values.phone,
    extension: values.extension,
    workLocation: values.workLocation,
  }
}

export function toUpdateRequest(values: EmployeeFormValues): UpdateEmployeeRequest {
  return {
    name: values.name,
    email: values.email,
    deptId: Number(values.deptId),
    position: values.position,
    employmentType: values.employmentType,
    hireDate: values.hireDate,
    managerId: values.managerId ? Number(values.managerId) : undefined,
    removeManager: !values.managerId,
    phone: values.phone,
    extension: values.extension,
    workLocation: values.workLocation,
    jobDuty: values.jobDuty,
  }
}

/** 임시 저장본을 읽는다. 예전 버전이 남긴 모르는 칸이나 글자가 아닌 값은 버린다. */
export function parseDraft(raw: unknown): EmployeeFormValues | null {
  if (typeof raw !== 'object' || raw === null) return null
  const saved = raw as Record<string, unknown>
  const entries = Object.keys(EMPTY_FORM)
    .filter((key) => key !== 'initialPassword' && typeof saved[key] === 'string')
    .map((key) => [key, saved[key]])
  return entries.length > 0 ? { ...EMPTY_FORM, ...Object.fromEntries(entries) } : null
}
