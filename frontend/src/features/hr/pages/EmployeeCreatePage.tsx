import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getApiErrorMessage } from '../../../shared/api/client'
import { loadLocal, removeLocal, saveLocal } from '../../../shared/platform/storage'
import { Avatar, Badge, Button } from '../../../shared/ui'
import { useAuthStore } from '../../../stores/authStore'
import { useCreateEmployeeMutation, useDepartmentsQuery } from '../api'
import { Breadcrumb } from '../components/Breadcrumb'
import { Card } from '../components/Card'
import { EmployeeForm } from '../components/EmployeeForm'
import { EMPTY_FORM, parseDraft, toCreateRequest, type EmployeeFormValues } from '../employeeForm'
import { statusBadge } from '../labels'
import styles from './EmployeeFormPage.module.css'

const HANDOVER_NOTICE = '사원번호와 초기 비밀번호는 직원에게 직접 알려 주세요'

const TIPS = [
  `${HANDOVER_NOTICE}.`,
  '연차는 입사일 기준으로 자동 계산돼요.',
  '역할에 따라 볼 수 있는 메뉴가 달라져요.',
  '비품 지급은 저장 후 비품관리에서 할 수 있어요.',
]

type CreatedAccount = { id: number; name: string; employeeNo: string; initialPassword: string }

// Figma "20 직원 추가"
export default function EmployeeCreatePage() {
  const navigate = useNavigate()
  const myId = useAuthStore((s) => s.employee?.id)
  const draftKey = `employee-draft:${myId}`
  const [values, setValues] = useState<EmployeeFormValues>(
    () => parseDraft(loadLocal(draftKey)) ?? EMPTY_FORM,
  )
  const [draftMessage, setDraftMessage] = useState<string | null>(null)
  const [created, setCreated] = useState<CreatedAccount | null>(null)
  const createMutation = useCreateEmployeeMutation()
  const departments = useDepartmentsQuery().data

  function handleSubmit() {
    const { initialPassword } = values
    createMutation.mutate(toCreateRequest(values), {
      onSuccess: ({ id, name, employeeNo }) => {
        removeLocal(draftKey)
        setCreated({ id, name, employeeNo, initialPassword })
      },
    })
  }

  function handleSaveDraft() {
    // 비밀번호는 기기에 남기지 않는다.
    const { initialPassword: _, ...draft } = values
    setDraftMessage(
      saveLocal(draftKey, draft)
        ? '이 기기에 임시 저장했어요. 초기 비밀번호는 저장하지 않아요.'
        : '이 기기에 저장할 수 없어요.',
    )
  }

  function handleAddAnother() {
    createMutation.reset()
    setValues(EMPTY_FORM)
    setDraftMessage(null)
    setCreated(null)
  }

  if (created) {
    return (
      <>
        <Breadcrumb current="직원 추가" />
        <Card>
          <div className={styles.done} role="status">
            <h2 className="text-heading-h2">{created.name}님의 계정을 만들었어요</h2>
            <p className={`text-body-medium ${styles.notice}`}>{HANDOVER_NOTICE}</p>
            <dl className={styles.account}>
              <dt className="text-label-medium">사원번호</dt>
              <dd className="text-heading-h3">{created.employeeNo}</dd>
              <dt className="text-label-medium">초기 비밀번호</dt>
              <dd className="text-heading-h3">{created.initialPassword}</dd>
            </dl>
            <p className={`text-body-regular ${styles.secondary}`}>
              초기 비밀번호는 이 화면을 벗어나면 다시 볼 수 없어요.
            </p>
            <div className={styles.doneActions}>
              <Button onClick={() => navigate(`/hr/employees/${created.id}`)}>
                직원 상세 보기
              </Button>
              <Button variant="secondary" onClick={handleAddAnother}>
                한 명 더 추가
              </Button>
            </div>
          </div>
        </Card>
      </>
    )
  }

  const deptName = departments?.find((d) => String(d.id) === values.deptId)?.name ?? '부서'
  const badge = statusBadge('INVITED', values.hireDate)

  return (
    <>
      <Breadcrumb current="직원 추가" />
      <div className={styles.body}>
        <EmployeeForm
          title="직원 추가"
          description="저장하면 사원번호가 자동으로 정해지고 계정이 만들어져요."
          values={values}
          onChange={setValues}
          onSubmit={handleSubmit}
          error={
            createMutation.isError
              ? getApiErrorMessage(createMutation.error, '직원을 추가하지 못했어요')
              : null
          }
          actions={
            <>
              {draftMessage && (
                <p className={`text-caption-regular ${styles.draftMessage}`} role="status">
                  {draftMessage}
                </p>
              )}
              <Button variant="ghost" onClick={() => navigate(-1)}>
                취소
              </Button>
              <Button variant="secondary" onClick={handleSaveDraft}>
                임시 저장
              </Button>
              <Button type="submit" disabled={createMutation.isPending}>
                {createMutation.isPending ? '저장하는 중...' : '저장하고 계정 만들기'}
              </Button>
            </>
          }
        />
        <aside className={styles.aside}>
          <Card title="등록 안내">
            <ul className={`text-body-regular ${styles.tips}`}>
              {TIPS.map((tip) => (
                <li key={tip}>{tip}</li>
              ))}
            </ul>
          </Card>
          <Card title="직원 카드 미리 보기">
            <div className={styles.preview}>
              <Avatar name={values.name} size="md" />
              <div className={styles.previewText}>
                <p className="text-body-medium">{values.name || '이름'}</p>
                <p className={`text-caption-regular ${styles.tertiary}`}>
                  {deptName} · {values.position}
                </p>
              </div>
              <Badge tone={badge.tone}>{badge.label}</Badge>
            </div>
          </Card>
        </aside>
      </div>
    </>
  )
}
