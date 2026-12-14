import { Button } from '../Button/Button'
import { Icon, type IconName } from '../Icon/Icon'
import styles from './EmptyState.module.css'

export type EmptyStateType = 'empty' | 'error' | 'no-access' | 'not-found'

type EmptyStateAction = {
  label: string
  onClick?: () => void
}

type EmptyStateProps = {
  type?: EmptyStateType
  title: string
  description: string
  primaryAction?: EmptyStateAction
  secondaryAction?: EmptyStateAction
  className?: string
}

const ICON_BY_TYPE: Record<EmptyStateType, IconName> = {
  empty: 'inbox',
  error: 'alert',
  'no-access': 'lock',
  'not-found': 'search',
}

const TONE_BY_TYPE: Record<EmptyStateType, 'brand' | 'danger' | 'neutral'> = {
  empty: 'brand',
  error: 'danger',
  'no-access': 'neutral',
  'not-found': 'brand',
}

export function EmptyState({
  type = 'empty',
  title,
  description,
  primaryAction,
  secondaryAction,
  className,
}: EmptyStateProps) {
  const tone = TONE_BY_TYPE[type]

  return (
    <div className={[styles.emptyState, className].filter(Boolean).join(' ')}>
      <div className={[styles.iconCircle, styles[tone]].join(' ')}>
        <Icon name={ICON_BY_TYPE[type]} size={24} />
      </div>
      <h3 className={styles.title}>{title}</h3>
      <p className={styles.description}>{description}</p>
      {(primaryAction || secondaryAction) && (
        <div className={styles.actions}>
          {primaryAction && (
            <Button variant="primary" onClick={primaryAction.onClick}>
              {primaryAction.label}
            </Button>
          )}
          {secondaryAction && (
            <Button variant="secondary" onClick={secondaryAction.onClick}>
              {secondaryAction.label}
            </Button>
          )}
        </div>
      )}
    </div>
  )
}
