// Ondam 로고 기호. 네 칸은 인사·예약·비품·일정, 가운데 원은 사람을 뜻합니다 (Figma node 70:8).
type LogoProps = {
  size?: number
  className?: string
}

export function Logo({ size = 32, className }: LogoProps) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 32 32"
      fill="none"
      className={className}
      aria-hidden="true"
    >
      <rect width="32" height="32" rx="7.46667" fill="var(--color-brand-primary)" />
      <rect x="5.86667" y="5.86667" width="9.06667" height="9.06667" rx="2.4" fill="white" />
      <rect
        x="17.0667"
        y="5.86667"
        width="9.06667"
        height="9.06667"
        rx="2.4"
        fill="var(--color-brand-sky)"
      />
      <rect
        x="5.86667"
        y="17.0667"
        width="9.06667"
        height="9.06667"
        rx="2.4"
        fill="var(--color-brand-sky)"
      />
      <rect x="17.0667" y="17.0667" width="9.06667" height="9.06667" rx="2.4" fill="white" />
      <circle cx="16" cy="16" r="5.33333" fill="var(--color-brand-primary)" />
      <circle cx="16" cy="16" r="3.46667" fill="var(--color-brand-point)" />
    </svg>
  )
}
