import { useState } from 'react'
import { AppLayout } from '../shared/layout'
import { Avatar, Badge, Button, EmptyState, Input, StatCard } from '../shared/ui'
import styles from './App.module.css'

// 2단계 끝 기준: 공통 UI 부품(Button, Input, Badge, Avatar, StatCard, EmptyState)과
// 레이아웃 부품(Sidebar, TopBar, AppLayout)을 한 화면에 모아 보여 주는 임시 화면입니다.
export default function App() {
  const [activeKey, setActiveKey] = useState('dashboard')

  const user = { name: '김지원', department: '개발팀', role: '사원' }

  return (
    <AppLayout
      pageTitle="공통 UI 부품"
      activeKey={activeKey}
      onNavigate={setActiveKey}
      user={user}
      onLogout={() => alert('로그아웃은 3단계(인증)에서 연결해요.')}
    >
      <section className={styles.section}>
        <div>
          <h2 className="text-heading-h2">Button</h2>
          <p className={`text-caption-regular ${styles.sectionDesc}`}>
            Primary는 화면마다 하나만 써요.
          </p>
        </div>
        <div className={styles.row}>
          <Button variant="primary">버튼</Button>
          <Button variant="secondary">버튼</Button>
          <Button variant="ghost">버튼</Button>
          <Button variant="primary" disabled>
            버튼
          </Button>
        </div>
      </section>

      <section className={styles.section}>
        <h2 className="text-heading-h2">Input</h2>
        <div className={styles.inputGrid}>
          <Input label="라벨" placeholder="입력해 주세요" />
          <Input label="라벨" placeholder="입력해 주세요" defaultValue="포커스 상태 예시" />
        </div>
      </section>

      <section className={styles.section}>
        <h2 className="text-heading-h2">Badge</h2>
        <div className={styles.row}>
          <Badge tone="success">재직</Badge>
          <Badge tone="warning">휴가</Badge>
          <Badge tone="danger">반려</Badge>
          <Badge tone="info">결재 대기</Badge>
          <Badge tone="neutral">보통</Badge>
        </div>
      </section>

      <section className={styles.section}>
        <h2 className="text-heading-h2">Avatar</h2>
        <div className={styles.avatarRow}>
          <Avatar name="김지원" />
          <Avatar name="이서연" />
          <Avatar name="박민준" />
        </div>
      </section>

      <section className={styles.section}>
        <h2 className="text-heading-h2">Stat Card</h2>
        <div className={styles.statGrid}>
          <StatCard label="전체 직원" value="128" description="지난달보다 4명 늘었어요" />
          <StatCard label="오늘 휴가" value="6" description="연차 4 · 반차 2" />
          <StatCard label="결재 대기" value="12" description="내가 처리할 문서" />
          <StatCard label="예약 중인 회의실" value="3" description="오늘 기준" />
        </div>
      </section>

      <section className={styles.section}>
        <h2 className="text-heading-h2">Empty State</h2>
        <div className={styles.emptyStateGrid}>
          <div className={styles.emptyStateCard}>
            <EmptyState
              type="empty"
              title="받은 결재가 없어요"
              description="새로 들어온 결재 문서가 여기에 보여요."
              primaryAction={{ label: '결재 작성하기' }}
            />
          </div>
          <div className={styles.emptyStateCard}>
            <EmptyState
              type="error"
              title="목록을 불러오지 못했어요"
              description="잠시 후 다시 시도해 주세요."
              primaryAction={{ label: '다시 불러오기' }}
            />
          </div>
          <div className={styles.emptyStateCard}>
            <EmptyState
              type="no-access"
              title="볼 수 있는 권한이 없어요"
              description="관리자에게 권한을 요청해 주세요."
              primaryAction={{ label: '권한 요청하기' }}
              secondaryAction={{ label: '대시보드로 가기' }}
            />
          </div>
          <div className={styles.emptyStateCard}>
            <EmptyState
              type="not-found"
              title="페이지를 찾을 수 없어요"
              description="주소가 바뀌었거나 없는 페이지예요."
              primaryAction={{ label: '대시보드로 가기' }}
              secondaryAction={{ label: '이전 페이지' }}
            />
          </div>
        </div>
      </section>
    </AppLayout>
  )
}
