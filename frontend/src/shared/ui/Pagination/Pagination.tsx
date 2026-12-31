import { Icon } from '../Icon/Icon'
import styles from './Pagination.module.css'

type PaginationProps = {
  /** 0부터 시작하는 지금 페이지 (서버의 page와 같음) */
  page: number
  totalPages: number
  summary?: string
  onChange: (page: number) => void
}

/** 처음·끝과 지금 페이지 앞뒤만 보여 주고, 건너뛴 곳은 null(…)로 둔다. */
function visiblePages(page: number, totalPages: number): (number | null)[] {
  const pages = Array.from({ length: totalPages }, (_, i) => i).filter(
    (i) => i === 0 || i === totalPages - 1 || Math.abs(i - page) <= 1,
  )
  return pages.flatMap((p, i) => (i > 0 && p - pages[i - 1] > 1 ? [null, p] : [p]))
}

export function Pagination({ page, totalPages, summary, onChange }: PaginationProps) {
  return (
    <nav className={styles.pagination} aria-label="페이지 이동">
      <p className={`text-caption-regular ${styles.summary}`}>{summary}</p>
      <button
        type="button"
        className={styles.arrow}
        aria-label="이전 페이지"
        disabled={page <= 0}
        onClick={() => onChange(page - 1)}
      >
        <Icon name="chevron-left" size={20} />
      </button>
      {visiblePages(page, totalPages).map((p, i) =>
        p === null ? (
          <span key={`gap-${i}`} className={`text-label-medium ${styles.page}`}>
            …
          </span>
        ) : (
          <button
            key={p}
            type="button"
            className={`text-label-medium ${styles.page} ${p === page ? styles.current : ''}`}
            aria-current={p === page ? 'page' : undefined}
            onClick={() => onChange(p)}
          >
            {p + 1}
          </button>
        ),
      )}
      <button
        type="button"
        className={styles.arrow}
        aria-label="다음 페이지"
        disabled={page >= totalPages - 1}
        onClick={() => onChange(page + 1)}
      >
        <Icon name="chevron-right" size={20} />
      </button>
    </nav>
  )
}
