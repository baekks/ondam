export type EmployeeRole = 'ADMIN' | 'TEAM_LEAD' | 'MEMBER'

export type EmployeeSummary = {
  id: number
  employeeNo: string
  name: string
  role: EmployeeRole
  position: string
  deptId: number | null
  deptName: string | null
  passwordChangeRequired: boolean
}

export type LoginRequest = {
  employeeNo: string
  password: string
  rememberMe: boolean
}

export type LoginResponse = {
  accessToken: string
  passwordChangeRequired: boolean
  employee: EmployeeSummary
}

export type RefreshResponse = {
  accessToken: string
  passwordChangeRequired: boolean
}

export type ChangePasswordRequest = {
  currentPassword: string
  newPassword: string
}
