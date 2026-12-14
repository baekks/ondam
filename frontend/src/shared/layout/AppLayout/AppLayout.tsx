import type { ReactNode } from 'react'
import { Sidebar, type SidebarUser } from '../Sidebar/Sidebar'
import { TopBar } from '../TopBar/TopBar'
import styles from './AppLayout.module.css'

type AppLayoutProps = {
  pageTitle: string
  activeKey: string
  onNavigate?: (key: string) => void
  user: SidebarUser
  onLogout?: () => void
  children: ReactNode
}

export function AppLayout({
  pageTitle,
  activeKey,
  onNavigate,
  user,
  onLogout,
  children,
}: AppLayoutProps) {
  return (
    <div className={styles.shell}>
      <Sidebar activeKey={activeKey} onNavigate={onNavigate} user={user} onLogout={onLogout} />
      <div className={styles.main}>
        <TopBar title={pageTitle} userName={user.name} hasUnreadNotifications />
        <main className={styles.content}>{children}</main>
      </div>
    </div>
  )
}
