import type { ChangeEvent } from 'react'
import { Avatar, Icon } from '../../ui'
import styles from './TopBar.module.css'

type TopBarProps = {
  title: string
  userName: string
  hasUnreadNotifications?: boolean
  onSearch?: (value: string) => void
  onOpenAiAssistant?: () => void
  onOpenNotifications?: () => void
}

export function TopBar({
  title,
  userName,
  hasUnreadNotifications,
  onSearch,
  onOpenAiAssistant,
  onOpenNotifications,
}: TopBarProps) {
  const handleSearchChange = (e: ChangeEvent<HTMLInputElement>) => onSearch?.(e.target.value)

  return (
    <header className={styles.topbar}>
      <h1 className={styles.title}>{title}</h1>

      <button type="button" className={styles.aiButton} onClick={onOpenAiAssistant}>
        <Icon name="sparkle" size={20} />
        <span>AI 비서</span>
        <span className={styles.shortcut}>⌘K</span>
      </button>

      <div className={styles.search}>
        <Icon name="search" size={20} />
        <input
          type="text"
          className={styles.searchInput}
          placeholder="사람, 문서, 일정 검색"
          onChange={handleSearchChange}
        />
      </div>

      <button
        type="button"
        className={styles.notifications}
        onClick={onOpenNotifications}
        aria-label="알림"
      >
        <Icon name="bell" size={20} />
        {hasUnreadNotifications && <span className={styles.notificationDot} />}
      </button>

      <Avatar name={userName} />
    </header>
  )
}
