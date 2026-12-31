import { useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { getApiErrorMessage } from '../../../shared/api/client'
import { Button } from '../../../shared/ui'
import { useEmployeeQuery, useUpdateEmployeeMutation } from '../api'
import { Breadcrumb } from '../components/Breadcrumb'
import { EmployeeForm } from '../components/EmployeeForm'
import { EmployeeLoadError } from '../components/EmployeeLoadError'
import { fromEmployee, toUpdateRequest } from '../employeeForm'
import type { EmployeeDetail } from '../types'
import styles from './EmployeeFormPage.module.css'

// 따로 그린 디자인이 없어서 "20 직원 추가"의 폼을 그대로 쓴다.
export default function EmployeeEditPage() {
  const id = Number(useParams().id)
  const { data: employee, error, refetch } = useEmployeeQuery(id)

  if (error) {
    return <EmployeeLoadError error={error} onRetry={refetch} />
  }
  if (!employee) {
    return <p className="text-body-regular">불러오는 중...</p>
  }
  return <EditForm key={employee.id} employee={employee} />
}

function EditForm({ employee }: { employee: EmployeeDetail }) {
  const navigate = useNavigate()
  const [values, setValues] = useState(() => fromEmployee(employee))
  const updateMutation = useUpdateEmployeeMutation(employee.id)

  function handleSubmit() {
    updateMutation.mutate(toUpdateRequest(values), {
      onSuccess: () => navigate(`/hr/employees/${employee.id}`, { replace: true }),
    })
  }

  return (
    <>
      <Breadcrumb current={`${employee.name} 정보 수정`} />
      <div className={styles.body}>
        <EmployeeForm
          title="직원 정보 수정"
          description="부서나 직급을 바꾸면 인사 이력에 남아요."
          values={values}
          onChange={setValues}
          onSubmit={handleSubmit}
          employee={employee}
          error={
            updateMutation.isError
              ? getApiErrorMessage(updateMutation.error, '직원 정보를 저장하지 못했어요')
              : null
          }
          actions={
            <>
              <Button variant="ghost" onClick={() => navigate(-1)}>
                취소
              </Button>
              <Button type="submit" disabled={updateMutation.isPending}>
                {updateMutation.isPending ? '저장하는 중...' : '저장'}
              </Button>
            </>
          }
        />
      </div>
    </>
  )
}
