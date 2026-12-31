import { formatYearMonth } from '../../../shared/utils/date'
import { HISTORY_LABELS } from '../labels'
import type { PersonnelHistory } from '../types'
import styles from './HistoryTimeline.module.css'

export function HistoryTimeline({ history }: { history: PersonnelHistory[] }) {
  if (history.length === 0) {
    return <p className={`text-body-regular ${styles.empty}`}>아직 인사 이력이 없어요.</p>
  }
  return (
    <ol className={styles.timeline}>
      {history.map((item) => (
        <li key={item.id} className={styles.item}>
          <time className={`text-caption-medium ${styles.date}`} dateTime={item.effectiveDate}>
            {formatYearMonth(item.effectiveDate)}
          </time>
          <span className={styles.rail} aria-hidden="true" />
          <div>
            <p className="text-body-medium">{HISTORY_LABELS[item.type]}</p>
            <p className={`text-caption-regular ${styles.content}`}>{item.content}</p>
          </div>
        </li>
      ))}
    </ol>
  )
}
