import styles from './Avatar.module.css'

type AvatarProps = {
  name: string
  size?: 'sm' | 'md' | 'lg'
  className?: string
}

export function Avatar({ name, size = 'sm', className }: AvatarProps) {
  const initial = name.trim().charAt(0) || '?'
  return (
    <div
      className={[styles.avatar, styles[size], className].filter(Boolean).join(' ')}
      title={name}
    >
      {initial}
    </div>
  )
}
