import { useId, type SelectHTMLAttributes } from 'react'
import styles from './Select.module.css'

export type SelectOption = { value: string; label: string }

type SelectProps = {
  label?: string
  placeholder?: string
  options: SelectOption[]
} & SelectHTMLAttributes<HTMLSelectElement>

// Figma Input과 같은 모양의 고르기 칸. placeholder는 값이 빈 글자인 첫 줄이 된다.
export function Select({ label, placeholder, options, id, className, ...rest }: SelectProps) {
  const generatedId = useId()
  const selectId = id ?? generatedId

  return (
    <div className={[styles.field, className].filter(Boolean).join(' ')}>
      {label && (
        <label className={`text-label-medium ${styles.label}`} htmlFor={selectId}>
          {label}
        </label>
      )}
      <select id={selectId} className={`text-body-regular ${styles.select}`} {...rest}>
        {placeholder !== undefined && <option value="">{placeholder}</option>}
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
    </div>
  )
}
