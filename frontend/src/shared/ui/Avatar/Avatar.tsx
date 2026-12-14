import styles from './Avatar.module.css'

type AvatarProps = {
  name: string
  className?: string
}

export function Avatar({ name, className }: AvatarProps) {
  const initial = name.trim().charAt(0) || '?'
  return (
    <div className={[styles.avatar, className].filter(Boolean).join(' ')} title={name}>
      {initial}
    </div>
  )
}
