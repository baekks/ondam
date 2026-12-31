import { formatDate, todayInKorea } from '../../../shared/utils/date'
import type { EmployeeStats } from '../types'
import { Card } from './Card'
import styles from './DepartmentChart.module.css'

// Figma 03의 색 순서. 부서 순서(sort_order)에 고정으로 붙여서 인원이 바뀌어도 부서 색은 그대로다.
const TONES = [styles.tone1, styles.tone2, styles.tone3, styles.tone4, styles.tone5]

type Segment = { key: string; name: string; count: number; tone: string }

function toSegments(departments: EmployeeStats['departments']): Segment[] {
  const segments = departments.slice(0, TONES.length).map((department, i) => ({
    key: String(department.id),
    name: department.name,
    count: department.employeeCount,
    tone: TONES[i],
  }))
  const rest = departments.slice(TONES.length)
  if (rest.length > 0) {
    segments.push({
      key: 'rest',
      name: `그 외 ${rest.length}개 부서`,
      count: rest.reduce((sum, department) => sum + department.employeeCount, 0),
      tone: styles.toneRest,
    })
  }
  return segments
}

/** 부서별 인원. 가로 막대 하나라 차트 라이브러리 없이 flex 비율로 그린다. 정확한 수는 아래 범례에 글자로 나온다. */
export function DepartmentChart({ stats }: { stats: EmployeeStats }) {
  const segments = toSegments(stats.departments)

  return (
    <Card
      title="부서별 인원"
      aside={
        <p className={`text-caption-regular ${styles.basis}`}>
          총 {stats.totalCount}명, {formatDate(todayInKorea())} 기준
        </p>
      }
    >
      <div className={styles.bar} aria-hidden="true">
        {segments
          .filter((segment) => segment.count > 0)
          .map((segment) => (
            <div
              key={segment.key}
              className={`${styles.segment} ${segment.tone}`}
              style={{ flexGrow: segment.count }}
              title={`${segment.name} ${segment.count}명`}
            />
          ))}
      </div>
      <ul className={styles.legend}>
        {segments.map((segment) => (
          <li key={segment.key} className={`text-label-medium ${styles.legendItem}`}>
            <span className={`${styles.swatch} ${segment.tone}`} />
            <span className={styles.legendName}>{segment.name}</span>
            {segment.count}명
          </li>
        ))}
      </ul>
    </Card>
  )
}
