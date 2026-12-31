import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from '../../shared/api/client'
import { useAuthStore } from '../../stores/authStore'
import { fetchMe } from '../auth/api'
import type {
  CreateEmployeeRequest,
  Department,
  EmployeeDetail,
  EmployeeListItem,
  EmployeeListParams,
  EmployeeStats,
  PageResponse,
  UpdateEmployeeRequest,
} from './types'

const PAGE_SIZE = 8 // Figma 03의 한 쪽 줄 수

// 직원이 바뀌면 목록·상세·통계가 함께 바뀌므로 모두 ['employees'] 아래에 둔다.
const EMPLOYEES = 'employees'
const DEPARTMENTS = 'departments'

export function useDepartmentsQuery() {
  return useQuery({
    queryKey: [DEPARTMENTS],
    queryFn: async () => (await api.get<Department[]>('/departments')).data,
  })
}

export function useEmployeeStatsQuery() {
  return useQuery({
    queryKey: [EMPLOYEES, 'stats'],
    queryFn: async () => (await api.get<EmployeeStats>('/employees/stats/by-department')).data,
  })
}

export function useEmployeesQuery(params: EmployeeListParams) {
  return useQuery({
    queryKey: [EMPLOYEES, 'list', params],
    queryFn: async () =>
      (
        await api.get<PageResponse<EmployeeListItem>>('/employees', {
          params: { ...params, size: PAGE_SIZE },
        })
      ).data,
    placeholderData: keepPreviousData,
  })
}

/** 직속 상사로 고를 수 있는 재직 중인 직원. */
export function useManagerCandidatesQuery() {
  return useQuery({
    queryKey: [EMPLOYEES, 'managers'],
    queryFn: async () =>
      (
        await api.get<PageResponse<EmployeeListItem>>('/employees', {
          params: { status: 'ACTIVE', size: 500, sort: 'name' },
        })
      ).data.content,
  })
}

export function useEmployeeQuery(id: number) {
  return useQuery({
    queryKey: [EMPLOYEES, 'detail', id],
    queryFn: async () => (await api.get<EmployeeDetail>(`/employees/${id}`)).data,
  })
}

function useInvalidateEmployees() {
  const queryClient = useQueryClient()
  return () =>
    Promise.all([
      queryClient.invalidateQueries({ queryKey: [EMPLOYEES] }),
      queryClient.invalidateQueries({ queryKey: [DEPARTMENTS] }),
    ])
}

export function useCreateEmployeeMutation() {
  const invalidate = useInvalidateEmployees()
  return useMutation({
    mutationFn: async (payload: CreateEmployeeRequest) =>
      (await api.post<EmployeeDetail>('/employees', payload)).data,
    onSuccess: invalidate,
  })
}

export function useUpdateEmployeeMutation(id: number) {
  const invalidate = useInvalidateEmployees()
  return useMutation({
    mutationFn: async (payload: UpdateEmployeeRequest) =>
      (await api.patch<EmployeeDetail>(`/employees/${id}`, payload)).data,
    onSuccess: async () => {
      await invalidate()
      // 내 정보를 고쳤으면 사이드바에 보이는 이름·부서도 새로 받는다. 실패해도 저장은 이미 끝났다.
      const { employee, setEmployee } = useAuthStore.getState()
      if (employee?.id === id) {
        await fetchMe().then(setEmployee, () => undefined)
      }
    },
  })
}
