import styles from './CenteredPage.module.css'

// 앱 시작 때 refresh로 로그인 상태를 복원하는 동안 잠깐 보여 주는 화면.
export default function RestoringScreen() {
  return (
    <div className={styles.shell}>
      <p className="text-body-regular">불러오는 중...</p>
    </div>
  )
}
