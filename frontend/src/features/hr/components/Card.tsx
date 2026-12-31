import type { ReactNode } from 'react'
import styles from './Card.module.css'

type CardProps = {
  title?: string
  aside?: ReactNode
  className?: string
  children: ReactNode
}

export function Card({ title, aside, className, children }: CardProps) {
  return (
    <section className={[styles.card, className].filter(Boolean).join(' ')}>
      {title && (
        <div className={styles.header}>
          <h3 className="text-heading-h3">{title}</h3>
          {aside}
        </div>
      )}
      {children}
    </section>
  )
}
