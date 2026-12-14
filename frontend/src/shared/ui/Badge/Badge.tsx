import type { ReactNode } from 'react'
import styles from './Badge.module.css'

export type BadgeTone = 'success' | 'warning' | 'danger' | 'info' | 'neutral'

type BadgeProps = {
  tone?: BadgeTone
  children: ReactNode
  className?: string
}

export function Badge({ tone = 'neutral', children, className }: BadgeProps) {
  return (
    <span
      className={['text-caption-medium', styles.badge, styles[tone], className]
        .filter(Boolean)
        .join(' ')}
    >
      {children}
    </span>
  )
}
