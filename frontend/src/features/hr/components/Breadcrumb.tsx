import { Link } from 'react-router-dom'
import { Icon } from '../../../shared/ui'
import styles from './Breadcrumb.module.css'

export function Breadcrumb({ current }: { current: string }) {
  return (
    <nav className={`text-label-medium ${styles.breadcrumb}`} aria-label="현재 위치">
      <Link to="/hr" className={styles.parent}>
        <Icon name="chevron-left" size={20} />
        직원 목록
      </Link>
      <Icon name="chevron-right" size={20} className={styles.separator} />
      <span aria-current="page">{current}</span>
    </nav>
  )
}
