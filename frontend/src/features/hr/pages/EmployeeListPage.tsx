import { useState, type FormEvent } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { getApiErrorMessage } from '../../../shared/api/client'
import { Avatar, Badge, Button, EmptyState, Icon, Pagination, Select } from '../../../shared/ui'
import { formatDate } from '../../../shared/utils/date'
import { useAuthStore } from '../../../stores/authStore'
import { useEmployeesQuery, useEmployeeStatsQuery } from '../api'
import { DepartmentChart } from '../components/DepartmentChart'
import { STATUS_LABELS, statusBadge } from '../labels'
import type { EmployeeStatus } from '../types'
import styles from './EmployeeListPage.module.css'

const STATUS_OPTIONS = Object.entries(STATUS_LABELS).map(([value, label]) => ({ value, label }))

function toNumber(value: string | null): number | undefined {
  return value !== null && /^\d+$/.test(value) ? Number(value) : undefined
}

// Figma "03 인사관리". 필터·검색·페이지는 주소에 두어서 상세에 다녀와도 그대로 남는다.
export default function EmployeeListPage() {
  const navigate = useNavigate()
  const isAdmin = useAuthStore((s) => s.employee?.role === 'ADMIN')
  const [searchParams, setSearchParams] = useSearchParams()

  const deptId = toNumber(searchParams.get('deptId'))
  const keyword = searchParams.get('keyword') ?? ''
  const statusParam = searchParams.get('status') ?? ''
  const status = statusParam in STATUS_LABELS ? (statusParam as EmployeeStatus) : undefined
  const page = toNumber(searchParams.get('page')) ?? 0
  const [filterOpen, setFilterOpen] = useState(status !== undefined)

  const statsQuery = useEmployeeStatsQuery()
  const employeesQuery = useEmployeesQuery({
    deptId,
    keyword: keyword || undefined,
    status,
    page,
  })
  const stats = statsQuery.data
  const result = employeesQuery.data

  /** 조건 하나를 바꾸고 첫 페이지로 돌아간다. */
  function changeFilter(key: 'deptId' | 'keyword' | 'status', value: string) {
    const next = new URLSearchParams(searchParams)
    if (value) next.set(key, value)
    else next.delete(key)
    next.delete('page')
    setSearchParams(next)
  }

  function changePage(nextPage: number) {
    const next = new URLSearchParams(searchParams)
    next.set('page', String(nextPage))
    setSearchParams(next)
  }

  function handleSearch(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    changeFilter('keyword', String(new FormData(e.currentTarget).get('keyword') ?? '').trim())
  }

  return (
    <>
      <div className={styles.toolbar}>
        <div className={styles.title}>
          <h2 className="text-heading-h2">직원 목록</h2>
          <p className={`text-body-regular ${styles.secondary}`}>
            {stats
              ? `총 ${stats.totalCount}명 · 재직 ${stats.activeCount} · 휴직 ${stats.onLeaveCount} · 첫 로그인 전 ${stats.invitedCount}`
              : '\u00a0'}
          </p>
        </div>
        {isAdmin && (
          <Button variant="secondary" disabled title="권한 관리는 아직 준비 중이에요">
            권한 관리
          </Button>
        )}
        <Button variant="secondary" disabled title="엑셀 내보내기는 아직 준비 중이에요">
          엑셀 내보내기
        </Button>
        {isAdmin && <Button onClick={() => navigate('/hr/employees/new')}>+ 직원 추가</Button>}
      </div>

      {stats && <DepartmentChart stats={stats} />}

      <div className={styles.filters}>
        <div className={styles.chips} role="group" aria-label="부서 필터">
          {[
            { id: undefined, name: '전체', employeeCount: stats?.totalCount },
            ...(stats?.departments ?? []),
          ].map((department) => (
            <button
              key={department.id ?? 'all'}
              type="button"
              className={`text-label-medium ${styles.chip}`}
              aria-pressed={department.id === deptId}
              onClick={() => changeFilter('deptId', department.id ? String(department.id) : '')}
            >
              {department.name} {department.employeeCount}
            </button>
          ))}
        </div>
        <form className={styles.search} role="search" onSubmit={handleSearch}>
          <Icon name="search" size={20} />
          {/* key: 주소의 검색어가 바뀌면(뒤로 가기, 메뉴 다시 누르기) 칸의 글자도 맞춘다 */}
          <input
            key={keyword}
            type="search"
            name="keyword"
            className={`text-body-regular ${styles.searchInput}`}
            defaultValue={keyword}
            placeholder="이름, 사번 검색"
            aria-label="이름, 사번 검색"
          />
        </form>
        <Button
          variant="secondary"
          icon={<Icon name="filter" size={20} />}
          aria-expanded={filterOpen}
          onClick={() => setFilterOpen((open) => !open)}
        >
          필터
        </Button>
      </div>

      {filterOpen && (
        <div className={styles.filterPanel}>
          <Select
            label="상태"
            placeholder="전체 (퇴사 제외)"
            options={STATUS_OPTIONS}
            value={status ?? ''}
            onChange={(e) => changeFilter('status', e.target.value)}
          />
        </div>
      )}

      {employeesQuery.isError ? (
        <div className={styles.tableCard}>
          <EmptyState
            type="error"
            title="직원 목록을 불러오지 못했어요"
            description={getApiErrorMessage(employeesQuery.error, '잠시 후 다시 시도해 주세요')}
            primaryAction={{ label: '다시 시도', onClick: () => employeesQuery.refetch() }}
          />
        </div>
      ) : result && result.content.length === 0 ? (
        <div className={styles.tableCard}>
          <EmptyState
            title="조건에 맞는 직원이 없어요"
            description="검색어나 필터를 바꿔 보세요."
            primaryAction={{ label: '조건 지우기', onClick: () => setSearchParams({}) }}
          />
        </div>
      ) : (
        <div className={styles.tableCard} aria-busy={employeesQuery.isFetching}>
          <table className={styles.table}>
            <thead>
              <tr className="text-caption-medium">
                <th className={styles.colName}>이름</th>
                <th className={styles.colNo}>사번</th>
                <th className={styles.colDept}>부서</th>
                <th className={styles.colPosition}>직급</th>
                <th className={styles.colDate}>입사일</th>
                <th>연락처</th>
                <th className={styles.colStatus}>상태</th>
              </tr>
            </thead>
            <tbody>
              {result?.content.map((employee) => {
                const badge = statusBadge(employee.status, employee.hireDate)
                return (
                  <tr key={employee.id} className="text-body-regular">
                    <td>
                      <Link to={`/hr/employees/${employee.id}`} className={styles.person}>
                        <Avatar name={employee.name} />
                        <span className={styles.personText}>
                          <span className="text-body-medium">{employee.name}</span>
                          <span className={`text-caption-regular ${styles.tertiary}`}>
                            {employee.email.split('@')[0]}
                          </span>
                        </span>
                      </Link>
                    </td>
                    <td>{employee.employeeNo}</td>
                    <td>{employee.deptName ?? '-'}</td>
                    <td>{employee.position}</td>
                    <td>{formatDate(employee.hireDate)}</td>
                    <td>{employee.phone ?? '-'}</td>
                    <td>
                      <Badge tone={badge.tone}>{badge.label}</Badge>
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
          {employeesQuery.isPending && (
            <p className={`text-body-regular ${styles.loading}`}>불러오는 중...</p>
          )}
        </div>
      )}

      {result && result.content.length > 0 && (
        <Pagination
          page={result.page}
          totalPages={result.totalPages}
          summary={`${result.page * result.size + 1}–${result.page * result.size + result.content.length} / ${result.totalElements}명`}
          onChange={changePage}
        />
      )}
    </>
  )
}
