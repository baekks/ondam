import { Avatar, Icon, Logo, type IconName } from '../../ui'
import styles from './Sidebar.module.css'

type NavItem = {
  key: string
  label: string
  icon: IconName
  unread?: number
}

const NAV_ITEMS: NavItem[] = [
  { key: 'dashboard', label: '대시보드', icon: 'home' },
  { key: 'hr', label: '인사관리', icon: 'users' },
  { key: 'reservation', label: '예약관리', icon: 'door' },
  { key: 'supplies', label: '비품관리', icon: 'package' },
  { key: 'schedule', label: '일정관리', icon: 'calendar' },
  { key: 'messenger', label: '사내메신저', icon: 'message', unread: 3 },
  { key: 'approval', label: '전자결재', icon: 'approval', unread: 2 },
  { key: 'notice', label: '공지사항', icon: 'notice' },
]

export type SidebarUser = {
  name: string
  department: string
  role: string
}

type SidebarProps = {
  activeKey: string
  onNavigate?: (key: string) => void
  user: SidebarUser
  onLogout?: () => void
}

export function Sidebar({ activeKey, onNavigate, user, onLogout }: SidebarProps) {
  return (
    <aside className={styles.sidebar}>
      <div className={styles.logo}>
        <Logo size={32} />
        <span className={styles.logoText}>Ondam</span>
      </div>

      <nav className={styles.nav}>
        {NAV_ITEMS.map((item) => (
          <button
            key={item.key}
            type="button"
            className={[styles.navItem, item.key === activeKey ? styles.active : '']
              .filter(Boolean)
              .join(' ')}
            onClick={() => onNavigate?.(item.key)}
            aria-current={item.key === activeKey ? 'page' : undefined}
          >
            <span className={styles.navIcon}>
              <Icon name={item.icon} size={20} />
            </span>
            <span className={styles.navLabel}>{item.label}</span>
            {item.unread ? <span className={styles.unreadBadge}>{item.unread}</span> : null}
          </button>
        ))}
      </nav>

      <div className={styles.spacer} />

      <div className={styles.profile}>
        <Avatar name={user.name} />
        <div className={styles.who}>
          <p className={styles.whoName}>{user.name}</p>
          <p className={styles.whoMeta}>
            {user.department} · {user.role}
          </p>
        </div>
        <button
          type="button"
          className={styles.logoutButton}
          onClick={onLogout}
          aria-label="로그아웃"
        >
          <Icon name="logout" size={20} />
        </button>
      </div>
    </aside>
  )
}
