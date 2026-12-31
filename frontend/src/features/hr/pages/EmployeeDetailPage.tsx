import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { Avatar, Badge, Button, Icon } from '../../../shared/ui'
import { formatDate, formatTenure, todayInKorea } from '../../../shared/utils/date'
import { useAuthStore } from '../../../stores/authStore'
import { useEmployeeQuery } from '../api'
import { Breadcrumb } from '../components/Breadcrumb'
import { Card } from '../components/Card'
import { EmployeeLoadError } from '../components/EmployeeLoadError'
import { HistoryTimeline } from '../components/HistoryTimeline'
import { EMPLOYMENT_TYPE_LABELS, statusBadge } from '../labels'
import styles from './EmployeeDetailPage.module.css'

const TABS = [
  { key: 'info', label: '기본 정보' },
  { key: 'attendance', label: '근태' },
  { key: 'leave', label: '연차' },
  { key: 'assets', label: '지급 비품' },
  { key: 'history', label: '인사 이력' },
]

// 근태·연차는 7단계, 지급 비품은 10단계에서 채운다. 그때까지는 빈 상태로 둔다.
const EMPTY_MESSAGES = {
  attendance: '아직 근태 기록이 없어요.',
  leave: '아직 연차 정보가 없어요.',
  assets: '지급받은 비품이 없어요.',
}

function EmptyMessage({ of }: { of: keyof typeof EMPTY_MESSAGES }) {
  return <p className={`text-body-regular ${styles.tertiary}`}>{EMPTY_MESSAGES[of]}</p>
}

// Figma "08 직원 상세"
export default function EmployeeDetailPage() {
  const id = Number(useParams().id)
  const navigate = useNavigate()
  const isAdmin = useAuthStore((s) => s.employee?.role === 'ADMIN')
  const [searchParams, setSearchParams] = useSearchParams()
  const tabParam = searchParams.get('tab')
  const tab = TABS.some(({ key }) => key === tabParam) ? tabParam : 'info'
  const { data: employee, error, refetch } = useEmployeeQuery(id)

  if (error) {
    return <EmployeeLoadError error={error} onRetry={refetch} />
  }
  if (!employee) {
    return <p className="text-body-regular">불러오는 중...</p>
  }

  const editPath = `/hr/employees/${employee.id}/edit`
  const badge = statusBadge(employee.status, employee.hireDate)
  const fields = [
    ['입사일', formatDate(employee.hireDate)],
    ['근속 기간', formatTenure(employee.hireDate, todayInKorea())],
    ['고용 형태', EMPLOYMENT_TYPE_LABELS[employee.employmentType]],
    ['근무지', employee.workLocation],
    ['직속 상사', employee.manager && `${employee.manager.name} ${employee.manager.position}`],
    ['담당 업무', employee.jobDuty],
  ]

  return (
    <>
      <Breadcrumb current={employee.name} />

      <section className={styles.profile}>
        <Avatar name={employee.name} size="lg" />
        <div className={styles.info}>
          <div className={styles.nameRow}>
            <h2 className="text-heading-h2">{employee.name}</h2>
            <Badge tone={badge.tone}>{badge.label}</Badge>
          </div>
          <p className={`text-body-regular ${styles.secondary}`}>
            {employee.deptName ?? '부서 없음'} · {employee.position} · 사번 {employee.employeeNo}
          </p>
          <div className={`text-caption-regular ${styles.contacts}`}>
            <span className={styles.contact}>
              <Icon name="mail" size={20} className={styles.tertiary} />
              {employee.email}
            </span>
            {employee.extension && (
              <span className={styles.contact}>
                <Icon name="message" size={20} className={styles.tertiary} />
                내선 {employee.extension}
              </span>
            )}
          </div>
        </div>
        <Button variant="secondary" disabled title="사내메신저는 아직 준비 중이에요">
          메시지 보내기
        </Button>
        {isAdmin && <Button onClick={() => navigate(editPath)}>정보 수정</Button>}
      </section>

      <nav className={styles.tabs} aria-label="직원 정보">
        {TABS.map(({ key, label }) => (
          <button
            key={key}
            type="button"
            className={`${key === tab ? 'text-body-medium' : 'text-body-regular'} ${styles.tab}`}
            aria-current={key === tab ? 'page' : undefined}
            onClick={() => setSearchParams(key === 'info' ? {} : { tab: key }, { replace: true })}
          >
            {label}
          </button>
        ))}
      </nav>

      {tab === 'info' && (
        <div className={styles.body}>
          <div className={styles.left}>
            <Card
              title="기본 정보"
              aside={
                isAdmin && (
                  <Link to={editPath} className={`text-label-medium ${styles.link}`}>
                    수정
                  </Link>
                )
              }
            >
              <dl className={styles.fields}>
                {fields.map(([label, value]) => (
                  <div key={label}>
                    <dt className={`text-caption-medium ${styles.tertiary}`}>{label}</dt>
                    <dd className="text-body-medium">{value || '-'}</dd>
                  </div>
                ))}
              </dl>
            </Card>
            <Card title="인사 이력">
              <HistoryTimeline history={employee.personnelHistory} />
            </Card>
          </div>
          <div className={styles.right}>
            <Card title="연차 현황">
              <EmptyMessage of="leave" />
            </Card>
            <Card title="지급 비품">
              <EmptyMessage of="assets" />
            </Card>
            <Card title={`${Number(todayInKorea().slice(5, 7))}월 근태`}>
              <EmptyMessage of="attendance" />
            </Card>
          </div>
        </div>
      )}
      {tab === 'history' && (
        <Card title="인사 이력">
          <HistoryTimeline history={employee.personnelHistory} />
        </Card>
      )}
      {tab === 'attendance' && (
        <Card title="근태">
          <EmptyMessage of="attendance" />
        </Card>
      )}
      {tab === 'leave' && (
        <Card title="연차">
          <EmptyMessage of="leave" />
        </Card>
      )}
      {tab === 'assets' && (
        <Card title="지급 비품">
          <EmptyMessage of="assets" />
        </Card>
      )}
    </>
  )
}
