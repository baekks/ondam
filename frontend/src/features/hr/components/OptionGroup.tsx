import { useId } from 'react'
import styles from './OptionGroup.module.css'

type OptionGroupProps<T extends string> = {
  label: string
  options: Record<T, string>
  value: T
  onChange: (value: T) => void
}

/** 몇 개 중 하나를 고르는 네모 버튼 줄 (고용 형태, Ondam 역할). */
export function OptionGroup<T extends string>({
  label,
  options,
  value,
  onChange,
}: OptionGroupProps<T>) {
  const name = useId()
  return (
    <fieldset className={styles.group}>
      <legend className={`text-label-medium ${styles.legend}`}>{label}</legend>
      <div className={styles.options}>
        {(Object.entries(options) as [T, string][]).map(([key, text]) => (
          <label key={key} className={`text-label-medium ${styles.option}`}>
            <input
              type="radio"
              className={styles.radio}
              name={name}
              checked={key === value}
              onChange={() => onChange(key)}
            />
            {text}
          </label>
        ))}
      </div>
    </fieldset>
  )
}
