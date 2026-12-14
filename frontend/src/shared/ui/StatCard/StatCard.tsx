import styles from './StatCard.module.css'

type StatCardProps = {
  label: string
  value: string | number
  description?: string
  className?: string
}

export function StatCard({ label, value, description, className }: StatCardProps) {
  return (
    <div className={[styles.card, className].filter(Boolean).join(' ')}>
      <p className={styles.label}>{label}</p>
      <p className={styles.value}>{value}</p>
      {description && <p className={styles.description}>{description}</p>}
    </div>
  )
}
