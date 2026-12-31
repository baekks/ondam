import type { FormEvent, ReactNode } from 'react'
import { Icon, Input, Select } from '../../../shared/ui'
import { useDepartmentsQuery, useManagerCandidatesQuery } from '../api'
import type { EmployeeFormValues } from '../employeeForm'
import { EMPLOYMENT_TYPE_LABELS, POSITIONS, ROLE_LABELS } from '../labels'
import type { EmployeeDetail } from '../types'
import styles from './EmployeeForm.module.css'
import { OptionGroup } from './OptionGroup'

const PASSWORD_PATTERN = '(?=.*[A-Za-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}'

type EmployeeFormProps = {
  title: string
  description: string
  values: EmployeeFormValues
  onChange: (values: EmployeeFormValues) => void
  onSubmit: () => void
  /** 수정할 때만 넘긴다. 있으면 사원번호를 잠그고 초기 비밀번호·역할 칸을 숨긴다. */
  employee?: EmployeeDetail
  error?: string | null
  actions: ReactNode
}

// Figma "20 직원 추가"의 폼. 직원 수정도 같은 폼을 쓴다.
export function EmployeeForm({
  title,
  description,
  values,
  onChange,
  onSubmit,
  employee,
  error,
  actions,
}: EmployeeFormProps) {
  const departments = useDepartmentsQuery().data ?? []
  const candidates = useManagerCandidatesQuery().data ?? []

  const managers = candidates
    .filter((candidate) => candidate.id !== employee?.id)
    .map(({ id, name, position }) => ({ id, name, position }))
  // 지금 상사가 휴직 등으로 후보에 없더라도 저장할 때 사라지지 않게 넣어 둔다.
  const currentManager = employee?.manager
  if (currentManager && !managers.some((manager) => manager.id === currentManager.id)) {
    managers.unshift(currentManager)
  }

  const positions = POSITIONS.includes(values.position)
    ? POSITIONS
    : [values.position, ...POSITIONS]

  function set<K extends keyof EmployeeFormValues>(key: K, value: EmployeeFormValues[K]) {
    onChange({ ...values, [key]: value })
  }

  /** 글자 칸 하나에 필요한 value, onChange 묶음. */
  function bind(key: keyof EmployeeFormValues) {
    return {
      value: values[key],
      onChange: (e: { target: { value: string } }) =>
        onChange({ ...values, [key]: e.target.value }),
    }
  }

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    onSubmit()
  }

  return (
    <form className={styles.form} onSubmit={handleSubmit}>
      <div className={styles.heading}>
        <h2 className="text-heading-h2">{title}</h2>
        <p className={`text-body-regular ${styles.secondary}`}>{description}</p>
      </div>

      <div className={styles.profile}>
        <button
          type="button"
          className={styles.photo}
          disabled
          title="사진 올리기는 아직 준비 중이에요"
        >
          <span className={styles.photoBox}>
            <Icon name="plus" size={20} />
          </span>
          <span className="text-caption-medium">사진 추가</span>
        </button>

        <div className={styles.twoColumns}>
          <Input label="이름" {...bind('name')} maxLength={30} required />
          <Input
            label="사원번호"
            placeholder="예: E2027001"
            {...bind('employeeNo')}
            maxLength={20}
            autoComplete="off"
            disabled={employee !== undefined}
            required
          />
          <Input
            label="회사 이메일"
            type="email"
            placeholder="name@company.com"
            {...bind('email')}
            maxLength={100}
            required
          />
          <Input
            label="휴대폰"
            type="tel"
            placeholder="010-0000-0000"
            {...bind('phone')}
            maxLength={20}
          />
          {employee ? (
            <Input label="담당 업무" className={styles.wide} {...bind('jobDuty')} maxLength={100} />
          ) : (
            <>
              <Input
                label="초기 비밀번호"
                placeholder="8자 이상, 영문·숫자·특수문자 포함"
                {...bind('initialPassword')}
                pattern={PASSWORD_PATTERN}
                title="8자 이상이면서 영문·숫자·특수문자를 모두 포함해야 해요"
                autoComplete="off"
                required
              />
              <p className={`text-body-regular ${styles.helper}`}>
                직원은 첫 로그인 때 이 비밀번호를 꼭 바꿔야 해요.
              </p>
            </>
          )}
        </div>
      </div>

      <hr className={styles.divider} />
      <h3 className="text-heading-h3">소속과 근무</h3>

      <div className={styles.threeColumns}>
        <Select
          label="부서"
          placeholder="부서 선택"
          options={departments.map((d) => ({ value: String(d.id), label: d.name }))}
          {...bind('deptId')}
          required
        />
        <Select
          label="직급"
          options={positions.map((position) => ({ value: position, label: position }))}
          {...bind('position')}
          required
        />
        <Select
          label="직속 상사"
          placeholder="없음"
          options={managers.map((m) => ({ value: String(m.id), label: `${m.name} ${m.position}` }))}
          {...bind('managerId')}
        />
        <Input label="입사일" type="date" {...bind('hireDate')} required />
        <Input label="근무지" placeholder="선택 입력" {...bind('workLocation')} maxLength={50} />
        <Input label="내선 번호" placeholder="선택 입력" {...bind('extension')} maxLength={10} />
      </div>

      <OptionGroup
        label="고용 형태"
        options={EMPLOYMENT_TYPE_LABELS}
        value={values.employmentType}
        onChange={(value) => set('employmentType', value)}
      />
      {!employee && (
        <OptionGroup
          label="Ondam 역할"
          options={ROLE_LABELS}
          value={values.role}
          onChange={(value) => set('role', value)}
        />
      )}

      {error && (
        <p className={`text-label-medium ${styles.error}`} role="alert">
          {error}
        </p>
      )}
      <div className={styles.actions}>{actions}</div>
    </form>
  )
}
