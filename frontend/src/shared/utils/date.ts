const KOREA_DATE = new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Seoul' })

/** 한국 기준 오늘 날짜 (YYYY-MM-DD). 서버의 LocalDate 문자열과 바로 비교할 수 있다. */
export function todayInKorea(): string {
  return KOREA_DATE.format(new Date())
}

/** 2024-03-04 → 2024.03.04 */
export function formatDate(date: string): string {
  return date.replaceAll('-', '.')
}

/** 2024-03-04 → 2024.03 */
export function formatYearMonth(date: string): string {
  return formatDate(date.slice(0, 7))
}

/** 입사일부터 기준일까지의 근속 기간. 예: 2년 9개월 */
export function formatTenure(hireDate: string, today: string): string {
  if (hireDate > today) return '입사 전'
  const [fromYear, fromMonth, fromDay] = hireDate.split('-').map(Number)
  const [toYear, toMonth, toDay] = today.split('-').map(Number)
  const months = (toYear - fromYear) * 12 + (toMonth - fromMonth) - (toDay < fromDay ? 1 : 0)
  if (months < 1) return '1개월 미만'
  const years = Math.floor(months / 12)
  const rest = months % 12
  return [years > 0 && `${years}년`, rest > 0 && `${rest}개월`].filter(Boolean).join(' ')
}
